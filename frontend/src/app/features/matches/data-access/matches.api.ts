import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

import {
  CreateMatchRequest,
  Match,
  MatchDetail,
  MatchStatus,
  UpdateMatchRequest,
} from 'app/features/matches/data-access/match.model';
import { DrawTeamsRequest, Team } from 'app/features/matches/data-access/team.model';
import { VotingStatus } from 'app/features/matches/data-access/voting.model';

@Service()
export class MatchesApi {
  private readonly http = inject(HttpClient);

  public listMatchesByGroup(groupId: string, status?: MatchStatus): Observable<Match[]> {
    const params = status ? new HttpParams().set('status', status) : undefined;
    return this.http.get<Match[]>(`/groups/${groupId}/matches`, { params });
  }

  public createMatch(groupId: string, request: CreateMatchRequest): Observable<Match> {
    return this.http.post<Match>(`/groups/${groupId}/matches`, request);
  }

  public updateMatch(matchId: string, request: UpdateMatchRequest): Observable<Match> {
    return this.http.patch<Match>(`/matches/${matchId}`, request);
  }

  public getMatchDetail(matchId: string): Observable<MatchDetail> {
    return this.http.get<MatchDetail>(`/matches/${matchId}`);
  }

  public getMatchTeams(matchId: string): Observable<Team[]> {
    return this.http.get<Team[]>(`/matches/${matchId}/teams`);
  }

  public drawTeams(matchId: string, teamCount: number): Observable<Team[]> {
    const body: DrawTeamsRequest = { teamCount };
    return this.http.post<Team[]>(`/matches/${matchId}/teams/draw`, body);
  }

  public deleteTeams(matchId: string): Observable<void> {
    return this.http.delete<void>(`/matches/${matchId}/teams`);
  }

  public completeMatch(matchId: string): Observable<Match> {
    return this.http.post<Match>(`/matches/${matchId}/complete`, null);
  }

  public cancelMatch(matchId: string): Observable<Match> {
    return this.http.post<Match>(`/matches/${matchId}/cancel`, null);
  }

  public getMyVotingStatus(matchId: string): Observable<VotingStatus> {
    return this.http.get<VotingStatus>(`/matches/${matchId}/votes/me`);
  }
}
