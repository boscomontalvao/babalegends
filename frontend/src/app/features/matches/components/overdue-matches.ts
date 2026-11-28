import { Component, computed, input, output, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Icon } from 'app/shared/icon/icon';
import {
  formatDayAndMonth,
  formatShortWeekdayName,
  formatTimeOfDay,
  parseLocalDateTime,
} from 'app/shared/utils/local-date-time';
import { Match } from 'app/features/matches/data-access/match.model';
import { ConfirmMatchStatusDialog } from 'app/features/matches/components/confirm-match-status-dialog';

/**
 * Scheduled matches whose start time has already passed. Organizers can complete them (opening
 * post-match voting) or cancel them; regular members see that resolution is pending.
 */
@Component({
  selector: 'app-overdue-matches',
  imports: [ConfirmMatchStatusDialog, Icon, RouterLink],
  templateUrl: './overdue-matches.html',
  host: {
    class: 'flex flex-col gap-4 rounded-2xl border border-warning/30 bg-surface p-[25px]',
  },
})
export class OverdueMatches {
  public readonly matches = input.required<Match[]>();
  public readonly canScheduleMatches = input(false);
  public readonly matchResolved = output<void>();

  private readonly confirmMatchStatusDialog = viewChild(ConfirmMatchStatusDialog);

  protected readonly matchItems = computed(() =>
    this.matches().map((match) => {
      const scheduledDate = parseLocalDateTime(match.scheduledAt);
      return {
        id: match.id,
        groupId: match.groupId,
        scheduledAtLabel: `${formatShortWeekdayName(scheduledDate)}, ${formatDayAndMonth(scheduledDate)} · ${formatTimeOfDay(scheduledDate)}`,
        location: match.location,
        confirmedLabel: `${match.confirmedCount}/${match.slots} confirmados`,
      };
    }),
  );

  protected openCompleteMatchDialog(matchId: string): void {
    this.confirmMatchStatusDialog()?.openDialog(matchId, 'complete');
  }

  protected openCancelMatchDialog(matchId: string): void {
    this.confirmMatchStatusDialog()?.openDialog(matchId, 'cancel');
  }

  protected handleMatchUpdated(): void {
    this.matchResolved.emit();
  }
}
