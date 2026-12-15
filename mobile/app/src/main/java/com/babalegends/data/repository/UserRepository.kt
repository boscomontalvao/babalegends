package com.babalegends.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ColorSpace
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.core.network.ApiErrorMapper
import com.babalegends.data.api.UserApi
import com.babalegends.data.dto.DeleteAccountRequestDto
import com.babalegends.data.dto.UpdateUserPasswordRequestDto
import com.babalegends.data.dto.UpdateUserProfileRequestDto
import com.babalegends.data.dto.UserResponseDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Provides profile updates, password changes, avatar management, and account deletion.
 */
@Singleton
class UserRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val userApi: UserApi,
    private val authRepository: AuthRepository,
    private val cardRepository: CardRepository,
    private val apiErrorMapper: ApiErrorMapper,
) {
    suspend fun updateUserName(newName: String): UserResponseDto {
        val trimmedName = newName.trim()
        val updatedUser = try {
            userApi.updateUserProfile(UpdateUserProfileRequestDto(newName = trimmedName))
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
        authRepository.updateCachedLoggedUser(updatedUser)
        cardRepository.notifyCardUpdated()
        return updatedUser
    }

    suspend fun updateUserEmail(newEmail: String, currentPassword: String): UserResponseDto {
        val updatedUser = try {
            userApi.updateUserProfile(
                UpdateUserProfileRequestDto(
                    newEmail = newEmail.trim(),
                    currentPassword = currentPassword,
                ),
            )
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
        authRepository.updateCachedLoggedUser(updatedUser)
        return updatedUser
    }

    suspend fun updateUserPassword(currentPassword: String, newPassword: String) {
        val response = try {
            userApi.updateUserPassword(
                UpdateUserPasswordRequestDto(
                    currentPassword = currentPassword,
                    newPassword = newPassword,
                ),
            )
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }

        if (!response.isSuccessful) {
            throw apiErrorMapper.mapApiError(HttpException(response))
        }
    }

    suspend fun updateUserProfilePicture(imageUri: Uri): UserResponseDto {
        val imagePart = prepareImagePart(context = context, imageUri = imageUri)
        val updatedUser = try {
            userApi.updateUserProfilePicture(image = imagePart)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
        authRepository.updateCachedLoggedUser(updatedUser)
        cardRepository.notifyCardUpdated()
        return updatedUser
    }

    suspend fun removeUserProfilePicture(): UserResponseDto {
        val updatedUser = try {
            userApi.removeUserProfilePicture()
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
        authRepository.updateCachedLoggedUser(updatedUser)
        cardRepository.notifyCardUpdated()
        return updatedUser
    }

    suspend fun deleteMyAccount(password: String) {
        val response = try {
            userApi.deleteMyAccount(DeleteAccountRequestDto(password = password))
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }

        if (!response.isSuccessful) {
            throw apiErrorMapper.mapApiError(HttpException(response))
        }
    }

    companion object {
        private const val IMAGE_PART_NAME = "image"
        private const val MAX_UPLOAD_BYTES = 5 * 1024 * 1024
        private const val MAX_RAW_READ_BYTES = 25 * 1024 * 1024
        private const val MAX_IMAGE_DIMENSION_PX = 2048
        private const val READ_BUFFER_SIZE = 8192
        private val JPEG_QUALITY_STEPS = listOf(90, 80, 70)

        internal suspend fun prepareImagePart(context: Context, imageUri: Uri): MultipartBody.Part =
            withContext(Dispatchers.IO) {
                val rawBytes = readUriBytesLimited(context = context, imageUri = imageUri)
                    ?: throw ApiError.Validation(messageResId = R.string.profile_error_invalid_image)

                val detected = detectSupportedImageFormat(rawBytes)
                val exifOrientation = readExifOrientation(rawBytes)
                if (detected != null &&
                    rawBytes.size <= MAX_UPLOAD_BYTES &&
                    !requiresExifOrientationTransform(exifOrientation)
                ) {
                    return@withContext MultipartBody.Part.createFormData(
                        IMAGE_PART_NAME,
                        "upload.${detected.extension}",
                        rawBytes.toRequestBody(detected.mediaType.toMediaType()),
                    )
                }

                val encoded = reencodeAsBoundedImage(
                    rawBytes = rawBytes,
                    detectedFormat = detected,
                    exifOrientation = exifOrientation,
                ) ?: throw ApiError.Validation(messageResId = R.string.profile_error_invalid_image)

                MultipartBody.Part.createFormData(
                    IMAGE_PART_NAME,
                    "upload.${encoded.format.extension}",
                    encoded.bytes.toRequestBody(encoded.format.mediaType.toMediaType()),
                )
            }

        private fun readUriBytesLimited(context: Context, imageUri: Uri): ByteArray? {
            val stream = runCatching { context.contentResolver.openInputStream(imageUri) }.getOrNull()
                ?: return null
            return stream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(READ_BUFFER_SIZE)
                var total = 0
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    total += read
                    if (total > MAX_RAW_READ_BYTES) {
                        return null
                    }
                    output.write(buffer, 0, read)
                }
                output.toByteArray().takeIf { it.isNotEmpty() }
            }
        }

        private fun readExifOrientation(rawBytes: ByteArray): Int =
            runCatching {
                ByteArrayInputStream(rawBytes).use { stream ->
                    ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL,
                    )
                }
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        private fun requiresExifOrientationTransform(orientation: Int): Boolean =
            orientation != ExifInterface.ORIENTATION_NORMAL &&
                orientation != ExifInterface.ORIENTATION_UNDEFINED

        private fun reencodeAsBoundedImage(
            rawBytes: ByteArray,
            detectedFormat: SupportedImageFormat?,
            exifOrientation: Int,
        ): EncodedImage? {
            val targetBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // ImageDecoder applies EXIF and HEIF/HEIC container transforms natively.
                decodeOrientedAndScaledWithImageDecoder(rawBytes)
            } else {
                decodeOrientedAndScaledWithBitmapFactory(
                    rawBytes = rawBytes,
                    exifOrientation = exifOrientation,
                )
            } ?: return null

            try {
                if (detectedFormat?.extension == "png" && targetBitmap.hasAlpha()) {
                    val output = ByteArrayOutputStream()
                    if (targetBitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                        val bytes = output.toByteArray()
                        if (bytes.size <= MAX_UPLOAD_BYTES) {
                            return EncodedImage(
                                bytes = bytes,
                                format = SupportedImageFormat(
                                    extension = "png",
                                    mediaType = "image/png",
                                ),
                            )
                        }
                    }
                }

                for (quality in JPEG_QUALITY_STEPS) {
                    val output = ByteArrayOutputStream()
                    if (targetBitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)) {
                        val bytes = output.toByteArray()
                        if (bytes.size <= MAX_UPLOAD_BYTES) {
                            return EncodedImage(
                                bytes = bytes,
                                format = SupportedImageFormat(
                                    extension = "jpg",
                                    mediaType = "image/jpeg",
                                ),
                            )
                        }
                    }
                }
                return null
            } finally {
                targetBitmap.recycle()
            }
        }

        @RequiresApi(Build.VERSION_CODES.P)
        private fun decodeOrientedAndScaledWithImageDecoder(rawBytes: ByteArray): Bitmap? =
            runCatching {
                val source = ImageDecoder.createSource(ByteBuffer.wrap(rawBytes))
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    // Software allocation is required so Bitmap.compress can read the pixels.
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
                    val width = info.size.width
                    val height = info.size.height
                    val maxDimension = max(width, height)
                    if (maxDimension > MAX_IMAGE_DIMENSION_PX) {
                        val scale = MAX_IMAGE_DIMENSION_PX.toFloat() / maxDimension.toFloat()
                        val targetWidth = (width * scale).roundToInt().coerceAtLeast(1)
                        val targetHeight = (height * scale).roundToInt().coerceAtLeast(1)
                        decoder.setTargetSize(targetWidth, targetHeight)
                    }
                }
            }.getOrNull()

        private fun decodeOrientedAndScaledWithBitmapFactory(
            rawBytes: ByteArray,
            exifOrientation: Int,
        ): Bitmap? {
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) ?: return null
            val matrix = Matrix()
            var needsTransform = true

            when (exifOrientation) {
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    matrix.setRotate(90f)
                    matrix.postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    matrix.setRotate(270f)
                    matrix.postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
                else -> needsTransform = false
            }

            val maxDimension = max(decoded.width, decoded.height)
            if (maxDimension > MAX_IMAGE_DIMENSION_PX) {
                val scale = MAX_IMAGE_DIMENSION_PX.toFloat() / maxDimension.toFloat()
                matrix.postScale(scale, scale)
                needsTransform = true
            }

            if (!needsTransform) {
                return decoded
            }

            return runCatching {
                val transformed = Bitmap.createBitmap(
                    decoded,
                    0,
                    0,
                    decoded.width,
                    decoded.height,
                    matrix,
                    true,
                )
                if (transformed !== decoded) {
                    decoded.recycle()
                }
                transformed
            }.getOrElse {
                decoded.recycle()
                null
            }
        }

        private data class EncodedImage(
            val bytes: ByteArray,
            val format: SupportedImageFormat,
        )

        private fun detectSupportedImageFormat(bytes: ByteArray): SupportedImageFormat? = when {
            bytes.size >= 3 &&
                (bytes[0].toInt() and 0xFF) == 0xFF &&
                (bytes[1].toInt() and 0xFF) == 0xD8 &&
                (bytes[2].toInt() and 0xFF) == 0xFF -> {
                SupportedImageFormat(extension = "jpg", mediaType = "image/jpeg")
            }
            bytes.size >= 8 &&
                (bytes[0].toInt() and 0xFF) == 0x89 &&
                bytes[1].toInt() == 0x50 &&
                bytes[2].toInt() == 0x4E &&
                bytes[3].toInt() == 0x47 &&
                bytes[4].toInt() == 0x0D &&
                bytes[5].toInt() == 0x0A &&
                bytes[6].toInt() == 0x1A &&
                bytes[7].toInt() == 0x0A -> {
                SupportedImageFormat(extension = "png", mediaType = "image/png")
            }
            bytes.size >= 12 &&
                bytes[0].toInt() == 0x52 &&
                bytes[1].toInt() == 0x49 &&
                bytes[2].toInt() == 0x46 &&
                bytes[3].toInt() == 0x46 &&
                bytes[8].toInt() == 0x57 &&
                bytes[9].toInt() == 0x45 &&
                bytes[10].toInt() == 0x42 &&
                bytes[11].toInt() == 0x50 -> {
                SupportedImageFormat(extension = "webp", mediaType = "image/webp")
            }
            else -> null
        }

        private data class SupportedImageFormat(
            val extension: String,
            val mediaType: String,
        )
    }
}
