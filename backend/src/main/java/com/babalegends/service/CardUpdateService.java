package com.babalegends.service;

import com.babalegends.domain.CardEvolutionCalculator;
import com.babalegends.domain.Score;
import com.babalegends.entity.GroupUserAttributes;
import com.babalegends.entity.Match;
import com.babalegends.entity.User;
import com.babalegends.entity.enums.MatchStatus;
import com.babalegends.entity.enums.VoteCategory;
import com.babalegends.repository.MatchRepository;
import com.babalegends.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardUpdateService {

    private final MatchRepository matchRepository;
    private final VoteRepository voteRepository;
    private final AttendanceService attendanceService;
    private final GroupService groupService;
    private final GroupUserAttributesService groupUserAttributesService;
    private final UserAttributesService userAttributesService;
    private final CardEvolutionCalculator cardEvolutionCalculator;

    @Value("${app.voting.window-hours:48}")
    private long votingWindowHours;

    @Transactional(readOnly = true)
    public List<UUID> findMatchIdsToCloseVoting() {
        Instant completedBefore = Instant.now().minus(Duration.ofHours(votingWindowHours));
        return matchRepository.findMatchIdsToCloseVoting(MatchStatus.COMPLETED, completedBefore);
    }

    @Transactional
    public void applyVotesToCards(UUID matchId) {
        Match match = matchRepository.findWithLockById(matchId).orElse(null);

        if (match == null || match.getStatus() != MatchStatus.COMPLETED || match.getVotesAppliedAt() != null) {
            return;
        }

        UUID groupId = match.getGroup().getId();
        List<UUID> participantsIds = attendanceService.listConfirmedUsers(matchId).stream()
                .map(User::getId)
                .toList();

        Map<UUID, GroupUserAttributes> cardsByPlayerId = groupUserAttributesService.getForUpdateByUserIds(groupId, participantsIds);
        if (cardsByPlayerId.size() < participantsIds.size()) {
            log.warn("Missing group card for {} participant(s) in match {} (group {})",
                    participantsIds.size() - cardsByPlayerId.size(), matchId, groupId);
        }

        Map<UUID, Map<VoteCategory, Integer>> currentCards = new HashMap<>();
        cardsByPlayerId.forEach((playerId, card) -> currentCards.put(playerId,
                mapAttributesToVoteCategories(card)));
        List<Score> scores = voteRepository.findByMatchId(matchId).stream()
                .map(vote -> new Score(vote.getVoted().getId(), vote.getCategory(), vote.getScore()))
                .toList();

        CardEvolutionCalculator.EvolutionResult evolution = cardEvolutionCalculator.evolveDetailed(currentCards, scores);
        evolution.cards().forEach((playerId, newValues) -> {
            GroupUserAttributes card = cardsByPlayerId.get(playerId);
            updateCard(card, newValues);
            if (evolution.calibratedPlayers().contains(playerId)) {
                card.setCalibrated(true);
            }
        });

        Set<UUID> activeCalibratedPlayers = groupService.filterActiveMemberIds(groupId, evolution.calibratedPlayers());
        userAttributesService.recalculateProfiles(activeCalibratedPlayers);

        match.setVotesAppliedAt(Instant.now());
        log.info("Applied {} scores from match {} to {} group cards ({} calibrated)",
                scores.size(), matchId, cardsByPlayerId.size(), evolution.calibratedPlayers().size());
    }

    private Map<VoteCategory, Integer> mapAttributesToVoteCategories(GroupUserAttributes groupAttributes) {
        Map<VoteCategory, Integer> attributeValues = new EnumMap<>(VoteCategory.class);
        attributeValues.put(VoteCategory.PACE, (int) groupAttributes.getPace());
        attributeValues.put(VoteCategory.SHOOTING, (int) groupAttributes.getShooting());
        attributeValues.put(VoteCategory.PASSING, (int) groupAttributes.getPassing());
        attributeValues.put(VoteCategory.DRIBBLING, (int) groupAttributes.getDribbling());
        attributeValues.put(VoteCategory.DEFENDING, (int) groupAttributes.getDefending());
        attributeValues.put(VoteCategory.PHYSICALITY, (int) groupAttributes.getPhysicality());
        return attributeValues;
    }

    private void updateCard(GroupUserAttributes groupAttributes, Map<VoteCategory, Integer> newValues) {
        groupAttributes.setPace(newValues.get(VoteCategory.PACE).shortValue());
        groupAttributes.setShooting(newValues.get(VoteCategory.SHOOTING).shortValue());
        groupAttributes.setPassing(newValues.get(VoteCategory.PASSING).shortValue());
        groupAttributes.setDribbling(newValues.get(VoteCategory.DRIBBLING).shortValue());
        groupAttributes.setDefending(newValues.get(VoteCategory.DEFENDING).shortValue());
        groupAttributes.setPhysicality(newValues.get(VoteCategory.PHYSICALITY).shortValue());
        groupAttributes.setOverall(newValues.get(VoteCategory.OVERALL).shortValue());
    }
}
