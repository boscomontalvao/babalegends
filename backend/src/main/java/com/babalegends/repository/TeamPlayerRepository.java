package com.babalegends.repository;

import com.babalegends.entity.TeamPlayer;
import com.babalegends.entity.enums.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface TeamPlayerRepository extends JpaRepository<TeamPlayer, UUID> {

    @Query("""
            select tp from TeamPlayer tp
            join fetch tp.user join fetch tp.team
            where tp.team.match.id = :matchId
            order by tp.team.name, tp.user.name
            """)
    List<TeamPlayer> findAllByMatchIdWithUserAndTeam(UUID matchId);

    @Query("""
            select tp from TeamPlayer tp
            join fetch tp.user join fetch tp.team
            where tp.team.match.id = :matchId
                and tp.team.id = (
                    select tp2.team.id from TeamPlayer tp2
                    where tp2.team.match.id = :matchId and tp2.user.id = :userId)
            """)
    List<TeamPlayer> findMyTeamPlayersByMatchIdAndUserIdWithUserAndTeam(UUID matchId, UUID userId);

    @Query("""
            select count(tp) > 0 from TeamPlayer tp
            where tp.user.id = :userId
                and tp.team.match.group.id = :groupId
                and tp.team.match.status = :status
            """)
    boolean existsByGroupIdAndUserIdAndMatchStatus(UUID groupId, UUID userId, MatchStatus status);

    @Modifying(flushAutomatically = true)
    @Query("""
            delete from TeamPlayer tp
            where tp.team.id in (select t.id from Team t where t.match.id = :matchId)
            """)
    void deleteByMatchId(UUID matchId);
}
