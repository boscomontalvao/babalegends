import { PlayerCard } from 'app/shared/player-card/card.model';

export interface Team {
  id: string;
  name: string;
  averageRating: number;
  players: PlayerCard[];
}

export interface DrawTeamsRequest {
  teamCount: number;
}

export const MIN_TEAMS = 2;
export const MIN_PLAYERS_PER_TEAM = 5;

export function calculateMaxTeamCount(confirmedCount: number): number {
  return Math.floor(confirmedCount / MIN_PLAYERS_PER_TEAM);
}

export function canDrawTeams(confirmedCount: number): boolean {
  return calculateMaxTeamCount(confirmedCount) >= MIN_TEAMS;
}
