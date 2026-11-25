package com.babalegends.service;

import com.babalegends.entity.Group;
import com.babalegends.entity.GroupUserAttributes;
import com.babalegends.entity.User;
import com.babalegends.exception.NotFoundException;
import com.babalegends.repository.GroupUserAttributesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupUserAttributesService {

    public static final int DEFAULT_RATING = 50;

    private final GroupUserAttributesRepository groupUserAttributesRepository;

    @Transactional
    public GroupUserAttributes createIfAbsent(Group group, User user) {
        return groupUserAttributesRepository.findByGroupIdAndUserId(group.getId(), user.getId())
                .orElseGet(() -> {
                    GroupUserAttributes attributes = new GroupUserAttributes();
                    attributes.setGroup(group);
                    attributes.setUser(user);
                    return groupUserAttributesRepository.save(attributes);
                });
    }

    @Transactional(readOnly = true)
    public Optional<GroupUserAttributes> findByGroupAndUser(UUID groupId, UUID userId) {
        return groupUserAttributesRepository.findByGroupIdAndUserId(groupId, userId);
    }

    @Transactional(readOnly = true)
    public GroupUserAttributes getByGroupAndUser(UUID groupId, UUID userId) {
        return groupUserAttributesRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new NotFoundException("Card not found."));
    }

    @Transactional
    public GroupUserAttributes getForUpdate(UUID groupId, UUID userId) {
        return groupUserAttributesRepository.findWithLockByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new NotFoundException("Card not found."));
    }

    @Transactional
    public Map<UUID, GroupUserAttributes> getForUpdateByUserIds(UUID groupId, Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return groupUserAttributesRepository.findWithLockByGroupIdAndUserIdsOrderByUserId(groupId, userIds).stream()
                .collect(Collectors.toMap(
                        attributes -> attributes.getUser().getId(),
                        Function.identity(),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    @Transactional(readOnly = true)
    public Map<UUID, Integer> getOverallsByGroupId(UUID groupId) {
        return groupUserAttributesRepository.findByGroupId(groupId).stream()
                .collect(Collectors.toMap(
                        attributes -> attributes.getUser().getId(),
                        attributes -> (int) attributes.getOverall()
                ));
    }

    @Transactional(readOnly = true)
    public Map<UUID, Short> getOverallsByGroupAndUserIds(UUID groupId, Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return groupUserAttributesRepository.findByGroupIdAndUserIdIn(groupId, userIds).stream()
                .collect(Collectors.toMap(
                        attributes -> attributes.getUser().getId(),
                        GroupUserAttributes::getOverall
                ));
    }

    @Transactional(readOnly = true)
    public Map<UUID, GroupUserAttributes> getByGroupAndUserIds(UUID groupId, Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return groupUserAttributesRepository.findByGroupIdAndUserIdIn(groupId, userIds).stream()
                .collect(Collectors.toMap(
                        attributes -> attributes.getUser().getId(),
                        Function.identity()
                ));
    }

    @Transactional(readOnly = true)
    public List<GroupUserAttributes> findActiveCalibratedByUserIds(Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return List.of();
        }
        return groupUserAttributesRepository.findActiveCalibratedByUserIds(userIds);
    }

    public void flush() {
        groupUserAttributesRepository.flush();
    }
}
