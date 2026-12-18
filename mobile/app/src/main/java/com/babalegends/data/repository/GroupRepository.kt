package com.babalegends.data.repository

import com.babalegends.core.network.ApiErrorMapper
import com.babalegends.data.api.GroupApi
import com.babalegends.data.dto.AddMemberRequestDto
import com.babalegends.data.dto.ChangeRoleRequestDto
import com.babalegends.data.dto.CreateGroupRequestDto
import com.babalegends.data.dto.GroupResponseDto
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.dto.MemberResponseDto
import com.babalegends.data.dto.UpdateGroupRequestDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides access to the authenticated user's groups, group members, and tracks the selected active group.
 */
@Singleton
class GroupRepository @Inject constructor(
    private val groupApi: GroupApi,
    private val apiErrorMapper: ApiErrorMapper,
) {
    private val _activeGroupId = MutableStateFlow<String?>(null)
    val activeGroupId: StateFlow<String?> = _activeGroupId.asStateFlow()

    private val _groupUpdates = MutableSharedFlow<GroupResponseDto>(extraBufferCapacity = 1)
    val groupUpdates: SharedFlow<GroupResponseDto> = _groupUpdates.asSharedFlow()
    private val _groupMembershipUpdates = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val groupMembershipUpdates: SharedFlow<Unit> = _groupMembershipUpdates.asSharedFlow()

    suspend fun getGroup(groupId: String): GroupResponseDto {
        return try {
            groupApi.getGroup(groupId = groupId)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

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

    suspend fun updateGroup(
        groupId: String,
        name: String? = null,
        allowMemberScheduling: Boolean? = null
    ): GroupResponseDto {
        return try {
            val updatedGroup = groupApi.updateGroup(
                groupId = groupId,
                request = UpdateGroupRequestDto(
                    name = name?.trim(),
                    allowMemberScheduling = allowMemberScheduling
                )
            )
            _groupUpdates.emit(updatedGroup)
            updatedGroup
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun addGroupMember(groupId: String, email: String): MemberResponseDto {
        return try {
            groupApi.addGroupMember(
                groupId = groupId,
                request = AddMemberRequestDto(email = email.trim()),
            )
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun listGroupMembers(groupId: String): List<MemberResponseDto> {
        return try {
            groupApi.listGroupMembers(groupId = groupId)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun changeMemberRole(
        groupId: String,
        userId: String,
        role: GroupRole,
    ): MemberResponseDto {
        return try {
            groupApi.changeMemberRole(
                groupId = groupId,
                userId = userId,
                request = ChangeRoleRequestDto(role = role),
            )
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun removeGroupMember(
        groupId: String,
        userId: String,
    ) {
        try {
            groupApi.removeGroupMember(groupId = groupId, userId = userId)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    fun notifyGroupMembershipUpdated() {
        _groupMembershipUpdates.tryEmit(Unit)
    }

    fun selectActiveGroup(groupId: String) {
        _activeGroupId.value = groupId
    }

    fun clearActiveGroup() {
        _activeGroupId.value = null
    }
}
