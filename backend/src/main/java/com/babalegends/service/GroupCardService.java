package com.babalegends.service;

import com.babalegends.domain.CardRedistributor;
import com.babalegends.dto.CardResponseDto;
import com.babalegends.dto.UpdateGroupCardRequestDto;
import com.babalegends.entity.GroupMember;
import com.babalegends.entity.GroupUserAttributes;
import com.babalegends.entity.enums.VoteCategory;
import com.babalegends.exception.ConflictException;
import com.babalegends.mapper.CardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GroupCardService {

    private final GroupService groupService;
    private final GroupUserAttributesService groupUserAttributesService;
    private final UserAttributesService userAttributesService;
    private final AttendanceService attendanceService;
    private final TeamService teamService;
    private final CardRedistributor cardRedistributor;
    private final CardMapper cardMapper;

    @Transactional(readOnly = true)
    public CardResponseDto getMyGroupCard(UUID requesterId, UUID groupId) {
        return getMemberGroupCard(requesterId, groupId, requesterId);
    }

    @Transactional(readOnly = true)
    public CardResponseDto getMemberGroupCard(UUID requesterId, UUID groupId, UUID targetUserId) {
        groupService.requireMember(groupId, requesterId);
        GroupMember target = groupService.findMemberOrThrow(groupId, targetUserId);
        GroupUserAttributes card = groupUserAttributesService.getByGroupAndUser(groupId, targetUserId);
        String cardPictureKey = userAttributesService.getCardPictureKeyByUserId(targetUserId);
        return cardMapper.convertAttributesToCardResponse(target.getUser(), card, cardPictureKey);
    }

    @Transactional
    public CardResponseDto updateMemberGroupCard(UUID requesterId,
                                                 UUID groupId,
                                                 UUID targetUserId,
                                                 UpdateGroupCardRequestDto request) {
        groupService.lockGroup(groupId);
        groupService.requireAdmin(groupId, requesterId);
        GroupMember target = groupService.findMemberOrThrow(groupId, targetUserId);

        if (attendanceService.hasPendingVoteApplication(groupId, targetUserId)) {
            throw new ConflictException("Cannot edit card while the player has pending match votes to be applied.");
        }

        if (teamService.isPlayerInScheduledMatchTeams(groupId, targetUserId)) {
            throw new ConflictException("Cannot edit card while the player is assigned to teams in a scheduled match.");
        }

        GroupUserAttributes card = groupUserAttributesService.getForUpdate(groupId, targetUserId);
        Map<VoteCategory, Integer> currentAttributes = toAttributeMap(card);

        Map<VoteCategory, Integer> newValues = (request.overall() != null)
                ? cardRedistributor.redistributeByOverall(currentAttributes, request.overall())
                : cardRedistributor.applyPartialAttributes(currentAttributes, request.attributes());

        applyValues(card, newValues);
        card.setCalibrated(true);

        userAttributesService.recalculateProfile(targetUserId);

        String cardPictureKey = userAttributesService.getCardPictureKeyByUserId(targetUserId);
        return cardMapper.convertAttributesToCardResponse(target.getUser(), card, cardPictureKey);
    }

    private Map<VoteCategory, Integer> toAttributeMap(GroupUserAttributes card) {
        Map<VoteCategory, Integer> attributes = new EnumMap<>(VoteCategory.class);
        attributes.put(VoteCategory.PACE, (int) card.getPace());
        attributes.put(VoteCategory.SHOOTING, (int) card.getShooting());
        attributes.put(VoteCategory.PASSING, (int) card.getPassing());
        attributes.put(VoteCategory.DRIBBLING, (int) card.getDribbling());
        attributes.put(VoteCategory.DEFENDING, (int) card.getDefending());
        attributes.put(VoteCategory.PHYSICALITY, (int) card.getPhysicality());
        return attributes;
    }

    private void applyValues(GroupUserAttributes card, Map<VoteCategory, Integer> newValues) {
        card.setPace(newValues.get(VoteCategory.PACE).shortValue());
        card.setShooting(newValues.get(VoteCategory.SHOOTING).shortValue());
        card.setPassing(newValues.get(VoteCategory.PASSING).shortValue());
        card.setDribbling(newValues.get(VoteCategory.DRIBBLING).shortValue());
        card.setDefending(newValues.get(VoteCategory.DEFENDING).shortValue());
        card.setPhysicality(newValues.get(VoteCategory.PHYSICALITY).shortValue());
        card.setOverall(newValues.get(VoteCategory.OVERALL).shortValue());
    }
}
