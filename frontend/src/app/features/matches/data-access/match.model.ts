export type MatchStatus = 'SCHEDULED' | 'CANCELLED' | 'COMPLETED';
export type AttendanceStatus = 'PENDING' | 'CONFIRMED' | 'DECLINED';

export interface Match {
  id: string;
  groupId: string;
  scheduledAt: string;
  location: string;
  slots: number;
  status: MatchStatus;
  confirmedCount: number;
}

export interface Attendance {
  userId: string;
  name: string;
  picture: string | null;
  status: AttendanceStatus;
  respondedAt: string | null;
}

export interface MatchDetail {
  match: Match;
  myStatus: AttendanceStatus | null;
  attendances: Attendance[];
}

/** Mirrors `CreateMatchRequestDto`. */
export interface CreateMatchRequest {
  /** Local date and time without a time zone, e.g. `2026-11-15T19:30:00`. */
  scheduledAt: string;
  location: string;
  slots: number;
}

/** Mirrors `UpdateMatchRequestDto`. Unchanged fields must be omitted. */
export interface UpdateMatchRequest {
  scheduledAt?: string;
  location?: string;
  slots?: number;
}
