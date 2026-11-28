import { Component, computed, input } from '@angular/core';

import { Avatar } from 'app/shared/avatar/avatar';
import { Attendance, AttendanceStatus } from 'app/features/matches/data-access/match.model';

/** Who confirmed, who has not answered yet, and who declined. */
@Component({
  selector: 'app-attendance-list',
  imports: [Avatar],
  templateUrl: './attendance-list.html',
  host: { class: 'flex flex-col gap-6' },
})
export class AttendanceList {
  public readonly attendances = input.required<Attendance[]>();

  protected readonly confirmedAttendances = computed(() =>
    this.filterAttendancesByStatus(this.attendances(), 'CONFIRMED'),
  );
  protected readonly pendingAttendances = computed(() =>
    this.filterAttendancesByStatus(this.attendances(), 'PENDING'),
  );
  protected readonly declinedAttendances = computed(() =>
    this.filterAttendancesByStatus(this.attendances(), 'DECLINED'),
  );

  private filterAttendancesByStatus(
    attendances: Attendance[],
    status: AttendanceStatus,
  ): Attendance[] {
    return attendances
      .filter((attendance) => attendance.status === status)
      .sort((firstAttendance, secondAttendance) =>
        firstAttendance.name.localeCompare(secondAttendance.name, 'pt-BR'),
      );
  }
}
