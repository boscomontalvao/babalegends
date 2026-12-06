package com.babalegends.data.repository

import com.babalegends.core.network.ApiErrorMapper
import com.babalegends.data.api.GroupApi
import com.babalegends.data.dto.CreateGroupRequestDto
import com.babalegends.data.dto.GroupResponseDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides access to the authenticated user's groups and tracks the selected active group.
 */
@Singleton
class GroupRepository @Inject constructor(
    private val groupApi: GroupApi,
    private val apiErrorMapper: ApiErrorMapper,
) {
    private val _activeGroupId = MutableStateFlow<String?>(null)
    val activeGroupId: StateFlow<String?> = _activeGroupId.asStateFlow()

    suspend fun listMyGroups(): List<GroupResponseDto> {
        return try {
            val groups = groupApi.listMyGroups()
            val resolvedActiveGroupId = groups.firstOrNull { it.id == _activeGroupId.value }?.id
                ?: groups.firstOrNull()?.id
            _activeGroupId.value = resolvedActiveGroupId
            groups
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun createGroup(
        name: String,
        allowMemberScheduling: Boolean,
    ): GroupResponseDto {
        return try {
            val createdGroup = groupApi.createGroup(
                CreateGroupRequestDto(
                    name = name.trim(),
                    allowMemberScheduling = allowMemberScheduling,
                ),
            )
            _activeGroupId.value = createdGroup.id
            createdGroup
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    fun selectActiveGroup(groupId: String) {
        _activeGroupId.value = groupId
    }

    fun clearActiveGroup() {
        _activeGroupId.value = null
    }
}
