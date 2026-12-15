package com.babalegends.data.repository

import android.content.Context
import android.net.Uri
import com.babalegends.core.network.ApiErrorMapper
import com.babalegends.data.api.CardApi
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.UpdateGroupCardRequestDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CardRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val cardApi: CardApi,
    private val apiErrorMapper: ApiErrorMapper,
) {
    private val _cardUpdates = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val cardUpdates: SharedFlow<Unit> = _cardUpdates.asSharedFlow()

    fun notifyCardUpdated() {
        _cardUpdates.tryEmit(Unit)
    }

    suspend fun getMyGroupCard(groupId: String): CardResponseDto {
        return try {
            cardApi.getMyGroupCard(groupId = groupId)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun getMemberGroupCard(
        groupId: String,
        userId: String,
    ): CardResponseDto {
        return try {
            cardApi.getMemberGroupCard(groupId = groupId, userId = userId)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun updateMemberGroupCard(
        groupId: String,
        userId: String,
        request: UpdateGroupCardRequestDto,
    ): CardResponseDto {
        val updatedCard = try {
            cardApi.updateMemberGroupCard(
                groupId = groupId,
                userId = userId,
                request = request,
            )
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
        notifyCardUpdated()
        return updatedCard
    }

    suspend fun getMyProfileCard(): CardResponseDto {
        return try {
            cardApi.getMyProfileCard()
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun updateMyCardPicture(imageUri: Uri): CardResponseDto {
        val imagePart = UserRepository.prepareImagePart(context = context, imageUri = imageUri)
        val updatedCard = try {
            cardApi.updateMyCardPicture(image = imagePart)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
        notifyCardUpdated()
        return updatedCard
    }

    suspend fun removeMyCardPicture(): CardResponseDto {
        val updatedCard = try {
            cardApi.removeMyCardPicture()
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
        notifyCardUpdated()
        return updatedCard
    }
}