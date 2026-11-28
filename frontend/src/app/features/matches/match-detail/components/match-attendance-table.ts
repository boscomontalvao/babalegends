import { Component, computed, input } from '@angular/core';

import { Avatar } from 'app/shared/avatar/avatar';
import { Icon } from 'app/shared/icon/icon';
import { Attendance, AttendanceStatus } from 'app/features/matches/data-access/match.model';
import { formatRespondedAtInstant } from 'app/features/matches/match-detail/match-detail-text';

interface AttendanceStatusBadgeStyle {
  label: string;
  pillClasses: string;
  dotClasses: string;
}

@Component({
  selector: 'app-match-attendance-table',
  imports: [Avatar, Icon],
  templateUrl: './match-attendance-table.html',
  host: {
    class: 'flex flex-col gap-3 rounded-xl bg-surface-raised p-4 shadow-md',
  },
})
export class MatchAttendanceTable {
  private readonly STATUS_STYLES: Record<AttendanceStatus, AttendanceStatusBadgeStyle> = {
    CONFIRMED: {
      label: 'Confirmado',
      pillClasses: 'bg-success/10 text-success',
      dotClasses: 'bg-success',
    },
    PENDING: {
      label: 'Pendente',
      pillClasses: 'bg-warning/10 text-warning',
      dotClasses: 'bg-warning',
    },
    DECLINED: {
      label: 'Recusou',
      pillClasses: 'bg-danger/10 text-danger',
      dotClasses: 'bg-danger',
    },
  };

  public readonly attendances = input.required<Attendance[]>();
  public readonly confirmedCount = input.required<number>();
  public readonly slots = input.required<number>();

  protected readonly isMatchFull = computed(
    () => this.slots() > 0 && this.confirmedCount() >= this.slots(),
  );
  protected readonly filledPercentage = computed(() =>
    this.slots() > 0
      ? Math.min(100, Math.round((this.confirmedCount() * 100) / this.slots()))
      : 0,
  );
  protected readonly attendanceRows = computed(() =>
    this.attendances().map((attendance) => ({
      userId: attendance.userId,
      name: attendance.name,
      picture: attendance.picture,
      statusStyle: this.STATUS_STYLES[attendance.status],
      respondedAtLabel: formatRespondedAtInstant(attendance.respondedAt),
    })),
  );
}
