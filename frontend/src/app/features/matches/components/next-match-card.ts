import { Component, computed, input, viewChild } from '@angular/core';

import { Icon } from '../../../shared/icon/icon';
import {
  formatDayAndMonth,
  formatTimeOfDay,
  formatWeekDayName,
  isSameCalendarWeek,
  parseLocalDateTime,
} from '../../../shared/utils/local-date-time';
import { MatchDetail } from '../data-access/match.model';
import { canDrawTeams, MIN_PLAYERS_PER_TEAM, MIN_TEAMS } from '../data-access/team.model';
import { AttendanceList } from './attendance-list';
import { DrawTeamsDialog } from './draw-teams-dialog';
import { MatchStatusBadge } from './match-status-badge';
import { SlotsProgress } from './slots-progress';

/** The next scheduled match: slots, attendance and, for admins, the team draw. */
@Component({
  selector: 'app-next-match-card',
  imports: [AttendanceList, DrawTeamsDialog, Icon, MatchStatusBadge, SlotsProgress],
  templateUrl: './next-match-card.html',
  host: { class: 'flex flex-col gap-6 rounded-2xl border border-border bg-surface p-[25px]' },
})
export class NextMatchCard {
  public readonly matchDetail = input.required<MatchDetail>();
  /** Only admins draw teams. Hiding the button is a courtesy: the backend decides. */
  public readonly canDrawTeams = input(false);
  public readonly currentDate = input<Date>();

  private readonly drawTeamsDialog = viewChild(DrawTeamsDialog);

  protected readonly match = computed(() => this.matchDetail().match);
  protected readonly matchTitle = computed(() => {
    const { scheduledAt, location } = this.match();
    const scheduledDate = parseLocalDateTime(scheduledAt);
    const referenceDate = this.currentDate() ?? new Date();
    const whenLabel = isSameCalendarWeek(scheduledDate, referenceDate)
      ? `${formatWeekDayName(scheduledDate)}, ${formatTimeOfDay(scheduledDate)}`
      : `${formatWeekDayName(scheduledDate)}, ${formatDayAndMonth(scheduledDate)} · ${formatTimeOfDay(scheduledDate)}`;
    return `${whenLabel} · ${location}`;
  });

  /** Why the draw is not available right now, or `undefined` when it is. */
  protected readonly drawBlockedReason = computed(() => {
    const { status, confirmedCount, scheduledAt } = this.match();
    if (status !== 'SCHEDULED') {
      return 'Só é possível sortear enquanto a partida está agendada.';
    }
    const referenceDate = this.currentDate() ?? new Date();
    if (parseLocalDateTime(scheduledAt).getTime() <= referenceDate.getTime()) {
      return 'O horário da partida já passou.';
    }
    if (!canDrawTeams(confirmedCount)) {
      return `Precisa de ao menos ${MIN_TEAMS * MIN_PLAYERS_PER_TEAM} confirmados (${MIN_TEAMS} times de ${MIN_PLAYERS_PER_TEAM}).`;
    }
    return undefined;
  });

  protected openDrawTeamsDialog(): void {
    this.drawTeamsDialog()?.openDialog();
  }
}
