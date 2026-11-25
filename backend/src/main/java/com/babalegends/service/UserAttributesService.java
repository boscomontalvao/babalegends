package com.babalegends.service;

import com.babalegends.dto.CardResponseDto;
import com.babalegends.dto.UserOverallDto;
import com.babalegends.entity.GroupUserAttributes;
import com.babalegends.entity.User;
import com.babalegends.entity.UserAttributes;
import com.babalegends.exception.NotFoundException;
import com.babalegends.infrastructure.FileStorageService;
import com.babalegends.infrastructure.FileTransactionSupport;
import com.babalegends.mapper.CardMapper;
import com.babalegends.repository.UserAttributesRepository;
import com.babalegends.util.ImageTypeDetector;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserAttributesService {

    private final UserAttributesRepository userAttributesRepository;
    private final GroupUserAttributesService groupUserAttributesService;
    private final FileStorageService fileStorageService;
    private final FileTransactionSupport fileTransactionSupport;
    private final CardMapper cardMapper;

    @Transactional(readOnly = true)
    public CardResponseDto getMyCard(UUID userId) {
        UserAttributes card = getByUserId(userId);
        return cardMapper.convertAttributesToCardResponse(card.getUser(), card);
    }

    public void createWithDefaultAttributes(User user) {
        UserAttributes userAttributes = new UserAttributes();
        userAttributes.setUser(user);
        userAttributesRepository.save(userAttributes);
    }

    @Transactional(readOnly = true)
    public UserAttributes getByUserId(UUID userId) {
        return userAttributesRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Card not found."));
    }

    @Transactional(readOnly = true)
    public Map<UUID, UserOverallDto> getOverallDtoByUserIds(Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return userAttributesRepository.findOverallByUserIds(userIds).stream()
                .collect(Collectors.toMap(UserOverallDto::userId, Function.identity()));
    }

    @Transactional(readOnly = true)
    public Map<UUID, UserAttributes> getAttributesByUserIds(Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return userAttributesRepository.findByUserIdIn(userIds).stream()
                .collect(Collectors.toMap(userAttributes -> userAttributes.getUser().getId(),
                        Function.identity()));
    }

    @Transactional(readOnly = true)
    public Map<UUID, String> getCardPictureKeysByUserIds(Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return userAttributesRepository.findByUserIdIn(userIds).stream()
                .filter(userAttributes -> userAttributes.getCardPicture() != null)
                .collect(Collectors.toMap(
                        userAttributes -> userAttributes.getUser().getId(),
                        UserAttributes::getCardPicture
                ));
    }

    @Transactional(readOnly = true)
    public String getCardPictureKeyByUserId(UUID userId) {
        return userAttributesRepository.findByUserId(userId)
                .map(UserAttributes::getCardPicture)
                .orElse(null);
    }

    @Transactional
    public void recalculateProfile(UUID userId) {
        recalculateProfiles(List.of(userId));
    }

    @Transactional
    public void recalculateProfiles(Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return;
        }

        List<UUID> sortedUserIds = userIds.stream()
                .distinct()
                .sorted()
                .toList();

        groupUserAttributesService.flush();

        List<UserAttributes> profileCards = userAttributesRepository.findWithLockByUserIdsOrderByUserId(sortedUserIds);
        Map<UUID, List<GroupUserAttributes>> activeCalibratedByUserId = groupUserAttributesService
                .findActiveCalibratedByUserIds(sortedUserIds)
                .stream()
                .collect(Collectors.groupingBy(attributes -> attributes.getUser().getId()));

        for (UserAttributes profileCard : profileCards) {
            List<GroupUserAttributes> groupCards = activeCalibratedByUserId.get(profileCard.getUser().getId());
            if (groupCards == null || groupCards.isEmpty()) {
                continue;
            }

            short pace = roundAverage(groupCards, GroupUserAttributes::getPace);
            short shooting = roundAverage(groupCards, GroupUserAttributes::getShooting);
            short passing = roundAverage(groupCards, GroupUserAttributes::getPassing);
            short dribbling = roundAverage(groupCards, GroupUserAttributes::getDribbling);
            short defending = roundAverage(groupCards, GroupUserAttributes::getDefending);
            short physicality = roundAverage(groupCards, GroupUserAttributes::getPhysicality);
            short overall = (short) Math.round((pace + shooting + passing + dribbling + defending + physicality) / 6.0);

            profileCard.setPace(pace);
            profileCard.setShooting(shooting);
            profileCard.setPassing(passing);
            profileCard.setDribbling(dribbling);
            profileCard.setDefending(defending);
            profileCard.setPhysicality(physicality);
            profileCard.setOverall(overall);
        }
    }

    @Transactional
    public CardResponseDto updateCardPicture(UUID userId, MultipartFile image) {
        String detectedExtension = ImageTypeDetector.detectImageExtension(image);

        UserAttributes card = getByUserId(userId);
        User user = card.getUser();

        String oldKey = card.getCardPicture();
        String newKey = fileStorageService.store("card", image, detectedExtension);
        fileTransactionSupport.deleteOnRollback(newKey);

        card.setCardPicture(newKey);
        fileTransactionSupport.deleteAfterCommit(oldKey);

        return cardMapper.convertAttributesToCardResponse(user, card);
    }

    @Transactional
    public CardResponseDto removeCardPicture(UUID userId) {
        UserAttributes card = getByUserId(userId);
        String oldKey = card.getCardPicture();
        card.setCardPicture(null);
        fileTransactionSupport.deleteAfterCommit(oldKey);
        return cardMapper.convertAttributesToCardResponse(card.getUser(), card);
    }

    @Transactional
    public String clearCardPicture(UUID userId) {
        UserAttributes card = getByUserId(userId);
        String oldKey = card.getCardPicture();
        card.setCardPicture(null);
        return oldKey;
    }

    private short roundAverage(List<GroupUserAttributes> cards, ToIntFunction<GroupUserAttributes> extractor) {
        return (short) Math.round(cards.stream().mapToInt(extractor).average().orElse(0));
    }
}
