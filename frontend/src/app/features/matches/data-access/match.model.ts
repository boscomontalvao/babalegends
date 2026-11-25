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
