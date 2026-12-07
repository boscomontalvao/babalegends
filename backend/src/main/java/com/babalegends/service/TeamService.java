package com.babalegends.service;

import com.babalegends.domain.RatedPlayer;
import com.babalegends.domain.TeamBalancer;
import com.babalegends.dto.CardResponseDto;
import com.babalegends.dto.MyTeamResponseDto;
import com.babalegends.dto.TeamResponseDto;
import com.babalegends.entity.GroupUserAttributes;
import com.babalegends.entity.Match;
import com.babalegends.entity.Team;
import com.babalegends.entity.TeamPlayer;
import com.babalegends.entity.User;
import com.babalegends.entity.enums.MatchStatus;
import com.babalegends.exception.ConflictException;
import com.babalegends.exception.NotFoundException;
import com.babalegends.mapper.CardMapper;
import com.babalegends.repository.TeamPlayerRepository;
import com.babalegends.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamService {

    private static final int MIN_PLAYERS_PER_TEAM = 5;
    private static final int DEFAULT_RATING = 50;

    private final MatchService matchService;
    private final TeamPlayerRepository teamPlayerRepository;
    private final GroupUserAttributesService groupUserAttributesService;
    private final UserAttributesService userAttributesService;
    private final GroupService groupService;
    private final AttendanceService attendanceService;
    private final TeamRepository teamRepository;
    private final TeamBalancer teamBalancer;
    private final CardMapper cardMapper;

    @Transactional
    public List<TeamResponseDto> drawTeams(UUID requesterId, UUID matchId, int teamCount) {
        Match match = matchService.requireMatchWithLockedGroupForUpdate(requesterId, matchId);
        UUID groupId = match.getGroup().getId();
        groupService.requireAdmin(groupId, requesterId);

        if (match.getStatus() != MatchStatus.SCHEDULED) {
            throw new ConflictException("Teams can only be drawn for scheduled matches.");
        }

        if (match.getScheduledAt().isBefore(LocalDateTime.now())) {
            throw new ConflictException("Cannot draw teams for a past match.");
        }

        List<User> confirmedUsers = attendanceService.listConfirmedUsers(matchId);
        int required = teamCount * MIN_PLAYERS_PER_TEAM;

        if (confirmedUsers.size() < required) {
            throw new ConflictException("At least " + required + " confirmed players are needed for "
                    + teamCount + " teams (" + confirmedUsers.size() + " confirmed)");
        }

        List<UUID> confirmedUsersIds = confirmedUsers.stream().map(User::getId).toList();
        Map<UUID, GroupUserAttributes> cardsByUserId = groupUserAttributesService.getByGroupAndUserIds(groupId, confirmedUsersIds);
        Map<UUID, String> cardPicturesByUserId = userAttributesService.getCardPictureKeysByUserIds(confirmedUsersIds);

        List<RatedPlayer> ratedPlayers = confirmedUsers.stream()
                .map(user -> new RatedPlayer(user, ratingOrDefault(cardsByUserId, user.getId())))
                .toList();

        List<List<RatedPlayer>> drawnTeams = teamBalancer.draw(ratedPlayers, teamCount);

        teamPlayerRepository.deleteByMatchId(matchId);
        teamRepository.deleteByMatchId(matchId);

        List<TeamResponseDto> result = new ArrayList<>();
        for (int i = 0; i < drawnTeams.size(); i++) {
            List<RatedPlayer> members = drawnTeams.get(i);

            Team team = new Team();
            team.setMatch(match);
            team.setName(teamName(i));
            teamRepository.save(team);

            teamPlayerRepository.saveAll(members.stream().map(player -> {
                TeamPlayer teamPlayer = new TeamPlayer();
                teamPlayer.setTeam(team);
                teamPlayer.setUser(player.user());
                return teamPlayer;
            }).toList());

            result.add(toDto(team, members, cardsByUserId, cardPicturesByUserId));
        }

        return result;
    }

    @Transactional
    public void deleteTeams(UUID requesterId, UUID matchId) {
        Match match = matchService.requireMatchForUpdate(requesterId, matchId);
        groupService.requireAdmin(match.getGroup().getId(), requesterId);

        if (match.getStatus() != MatchStatus.SCHEDULED) {
            throw new ConflictException("Teams can only be deleted for scheduled matches.");
        }

        if (match.getScheduledAt().isBefore(LocalDateTime.now())) {
            throw new ConflictException("Cannot delete teams for a past match.");
        }

        teamPlayerRepository.deleteByMatchId(matchId);
        teamRepository.deleteByMatchId(matchId);
    }

    @Transactional(readOnly = true)
    public boolean isPlayerInScheduledMatchTeams(UUID groupId, UUID userId) {
        return teamPlayerRepository.existsByGroupIdAndUserIdAndMatchStatus(groupId, userId, MatchStatus.SCHEDULED);
    }

    @Transactional(readOnly = true)
    public List<TeamResponseDto> getTeams(UUID requesterId, UUID matchId) {
        Match match = matchService.requireMatchAccess(requesterId, matchId);
        UUID groupId = match.getGroup().getId();

        List<TeamPlayer> teamPlayers = teamPlayerRepository.findAllByMatchIdWithUserAndTeam(matchId);

        if (teamPlayers.isEmpty()) {
            return List.of();
        }

        Set<UUID> playerIds = teamPlayers.stream()
                .map(teamPlayer -> teamPlayer.getUser().getId())
                .collect(Collectors.toSet());

        Map<UUID, GroupUserAttributes> cardsByUserId = groupUserAttributesService.getByGroupAndUserIds(groupId, playerIds);
        Map<UUID, String> cardPicturesByUserId = userAttributesService.getCardPictureKeysByUserIds(playerIds);

        Map<UUID, List<TeamPlayer>> byTeam = teamPlayers.stream()
                .collect(Collectors.groupingBy(teamPlayer ->
                        teamPlayer.getTeam().getId(), LinkedHashMap::new, Collectors.toList())
                );

        return byTeam.values().stream().map(list -> {
            Team team = list.getFirst().getTeam();
            List<RatedPlayer> members = list.stream()
                    .map(teamPlayer -> new RatedPlayer(teamPlayer.getUser(),
                            ratingOrDefault(cardsByUserId, teamPlayer.getUser().getId())))
                    .toList();
            return toDto(team, members, cardsByUserId, cardPicturesByUserId);
        }).toList();
    }

    @Transactional(readOnly = true)
    public MyTeamResponseDto getMyTeam(UUID requesterId, UUID matchId) {
        Match match = matchService.requireMatchAccess(requesterId, matchId);
        UUID groupId = match.getGroup().getId();

        List<TeamPlayer> myTeamPlayers = teamPlayerRepository.findMyTeamPlayersByMatchIdAndUserIdWithUserAndTeam(
                matchId, requesterId);

        if (myTeamPlayers.isEmpty()) {
            throw new NotFoundException("You are not in a team for this match.");
        }

        List<UUID> myTeamPlayersIds = myTeamPlayers.stream()
                .map(teamPlayer -> teamPlayer.getUser().getId())
                .toList();

        Map<UUID, GroupUserAttributes> cardsByUserId = groupUserAttributesService.getByGroupAndUserIds(groupId, myTeamPlayersIds);
        Map<UUID, String> cardPicturesByUserId = userAttributesService.getCardPictureKeysByUserIds(myTeamPlayersIds);

        List<CardResponseDto> players = myTeamPlayers.stream()
                .map(teamPlayer -> toCardDto(teamPlayer.getUser(), cardsByUserId, cardPicturesByUserId))
                .sorted(Comparator.comparingInt(CardResponseDto::overall).reversed())
                .toList();

        int averageRating = (int) Math.round(players.stream()
                .mapToInt(CardResponseDto::overall)
                .average()
                .orElse(0));

        return new MyTeamResponseDto(myTeamPlayers.getFirst().getTeam().getName(), averageRating, players);
    }

    private String teamName(int index) {
        return String.valueOf((char) ('A' + index));
    }

    private int ratingOrDefault(Map<UUID, GroupUserAttributes> cardsByUserId, UUID userId) {
        GroupUserAttributes attributes = cardsByUserId.get(userId);
        return attributes == null ? DEFAULT_RATING : attributes.getOverall();
    }

    private CardResponseDto toCardDto(User user,
                                      Map<UUID, GroupUserAttributes> cardsByUserId,
                                      Map<UUID, String> cardPicturesByUserId) {
        GroupUserAttributes groupAttributes = cardsByUserId.get(user.getId());
        String cardPictureKey = cardPicturesByUserId.get(user.getId());
        if (groupAttributes == null) {
            return new CardResponseDto(
                    user.getId(),
                    user.getName(),
                    cardMapper.getPictureUrl(cardPictureKey, user.getPicture()),
                    DEFAULT_RATING,
                    DEFAULT_RATING,
                    DEFAULT_RATING,
                    DEFAULT_RATING,
                    DEFAULT_RATING,
                    DEFAULT_RATING,
                    DEFAULT_RATING,
                    false
            );
        }
        return cardMapper.convertAttributesToCardResponse(user, groupAttributes, cardPictureKey);
    }

    private TeamResponseDto toDto(Team team,
                                  List<RatedPlayer> members,
                                  Map<UUID, GroupUserAttributes> cardsByUserId,
                                  Map<UUID, String> cardPicturesByUserId) {
        List<CardResponseDto> players = members.stream()
                .sorted(Comparator.comparingInt(RatedPlayer::rating).reversed())
                .map(member -> toCardDto(member.user(), cardsByUserId, cardPicturesByUserId))
                .toList();

        int averageRating = (int) Math.round(members.stream().mapToInt(RatedPlayer::rating)
                .average().orElse(0));
        return new TeamResponseDto(team.getId(), team.getName(), averageRating, players);
    }
}
