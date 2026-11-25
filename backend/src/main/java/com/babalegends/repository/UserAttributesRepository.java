package com.babalegends.repository;

import com.babalegends.dto.UserOverallDto;
import com.babalegends.entity.UserAttributes;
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
public interface UserAttributesRepository extends JpaRepository<UserAttributes, UUID> {

    @Query("""
            select new com.babalegends.dto.UserOverallDto(ua.user.id, ua.overall, ua.cardPicture)
            from UserAttributes ua
            where ua.user.id in :userIds
            """)
    List<UserOverallDto> findOverallByUserIds(Collection<UUID> userIds);

    List<UserAttributes> findByUserIdIn(Collection<UUID> userIds);

    Optional<UserAttributes> findByUserId(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select ua from UserAttributes ua where ua.user.id in :userIds order by ua.user.id")
    List<UserAttributes> findWithLockByUserIdsOrderByUserId(Collection<UUID> userIds);
}
