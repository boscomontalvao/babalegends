/** Mirrors `TeamPlayerResponseDto`. */
export interface TeamPlayer {
  userId: string;
  name: string;
  /** Ready-to-use URL, or `null` when the player has no picture. */
  pictureUrl: string | null;
  /** Integer, 0-100. */
  rating: number;
}

/** Mirrors `TeamResponseDto`. Teams are named `A`, `B`, `C`... */
export interface Team {
  id: string;
  name: string;
  /** Integer, 0-100. */
  averageRating: number;
  players: TeamPlayer[];
}

/** Mirrors `DrawTeamsRequestDto`. */
export interface DrawTeamsRequest {
  teamCount: number;
}

export const MIN_TEAMS = 2;
export const MIN_PLAYERS_PER_TEAM = 5;

/** The most teams the confirmed players can fill (at least 5 per team). Below 2 the draw is not possible. */
export function calculateMaxTeamCount(confirmedCount: number): number {
  return Math.floor(confirmedCount / MIN_PLAYERS_PER_TEAM);
}

export function canDrawTeams(confirmedCount: number): boolean {
  return calculateMaxTeamCount(confirmedCount) >= MIN_TEAMS;
}
