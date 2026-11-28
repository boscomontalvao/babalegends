import { Component, computed, input, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Icon } from 'app/shared/icon/icon';
import {
  formatDayAndMonth,
  formatTimeOfDay,
  formatWeekDayName,
  isSameCalendarWeek,
  parseLocalDateTime,
} from 'app/shared/utils/local-date-time';
import { MatchDetail } from 'app/features/matches/data-access/match.model';
import { canDrawTeams, MIN_PLAYERS_PER_TEAM, MIN_TEAMS } from 'app/features/matches/data-access/team.model';
import { AttendanceList } from 'app/features/matches/components/attendance-list';
import { DrawTeamsDialog } from 'app/features/matches/components/draw-teams-dialog';
import { MatchStatusBadge } from 'app/features/matches/components/match-status-badge';
import { SlotsProgress } from 'app/features/matches/components/slots-progress';

@Component({
  selector: 'app-next-match-card',
  imports: [AttendanceList, DrawTeamsDialog, Icon, MatchStatusBadge, RouterLink, SlotsProgress],
  templateUrl: './next-match-card.html',
  host: { class: 'flex flex-col gap-6 rounded-2xl border border-border bg-surface p-[25px]' },
})
export class NextMatchCard {
  public readonly matchDetail = input.required<MatchDetail>();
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
