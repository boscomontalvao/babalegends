package com.babalegends.repository;

import com.babalegends.entity.GroupMember;
import com.babalegends.entity.User;
import com.babalegends.entity.enums.GroupRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, UUID> {

    Optional<GroupMember> findByGroupIdAndUserId(UUID groupId, UUID userId);

    @Query("select gm from GroupMember gm join fetch gm.user where gm.group.id = :groupId and gm.user.id = :userId")
    Optional<GroupMember> findByGroupIdAndUserIdWithUser(UUID groupId, UUID userId);

    boolean existsByGroupIdAndUserId(UUID groupId, UUID userId);

    long countByGroupId(UUID groupId);

    long countByGroupIdAndRole(UUID groupId, GroupRole role);

    @Query("select gm from GroupMember gm join fetch gm.group where gm.user.id = :userId order by gm.group.name")
    List<GroupMember> findAllByUserIdWithGroup(UUID userId);

    @Query("select gm from GroupMember gm join fetch gm.user where gm.group.id = :groupId order by gm.group.name")
    List<GroupMember> findAllByGroupIdWithUser(UUID groupId);

    @Query("select gm.user.id from GroupMember gm where gm.group.id = :groupId and gm.user.id in :userIds")
    Set<UUID> findUserIdsByGroupIdAndUserIdIn(UUID groupId, Collection<UUID> userIds);

    UUID user(User user);
}
