package com.babalegends.repository;

import com.babalegends.entity.GroupUserAttributes;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GroupUserAttributesRepository extends JpaRepository<GroupUserAttributes, UUID> {

    Optional<GroupUserAttributes> findByGroupIdAndUserId(UUID groupId, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select gua from GroupUserAttributes gua where gua.group.id = :groupId and gua.user.id = :userId")
    Optional<GroupUserAttributes> findWithLockByGroupIdAndUserId(UUID groupId, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select gua from GroupUserAttributes gua
            where gua.group.id = :groupId and gua.user.id in :userIds
            order by gua.user.id
            """)
    List<GroupUserAttributes> findWithLockByGroupIdAndUserIdsOrderByUserId(UUID groupId, Collection<UUID> userIds);

    List<GroupUserAttributes> findByGroupId(UUID groupId);

    List<GroupUserAttributes> findByGroupIdAndUserIdIn(UUID groupId, Collection<UUID> userIds);

    @Query("""
            select gua from GroupUserAttributes gua
            where gua.user.id in :userIds
                and gua.calibrated = true
                and exists (
                    select 1 from GroupMember gm
                    where gm.group = gua.group and gm.user = gua.user
                )
            """)
    List<GroupUserAttributes> findActiveCalibratedByUserIds(Collection<UUID> userIds);
}
