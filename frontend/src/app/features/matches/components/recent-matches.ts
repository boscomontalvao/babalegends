import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Icon } from 'app/shared/icon/icon';
import {
  formatDayAndMonth,
  formatShortWeekdayName,
  formatTimeOfDay,
  parseLocalDateTime,
} from 'app/shared/utils/local-date-time';
import { Match } from 'app/features/matches/data-access/match.model';
import { MatchStatusBadge } from 'app/features/matches/components/match-status-badge';

/** "Últimas partidas": finished or cancelled matches, already sorted by the caller. */
@Component({
  selector: 'app-recent-matches',
  imports: [Icon, MatchStatusBadge, RouterLink],
  templateUrl: './recent-matches.html',
  host: { class: 'flex flex-col gap-4 rounded-2xl border border-border bg-surface p-[25px]' },
})
export class RecentMatches {
  public readonly matches = input.required<Match[]>();

  protected readonly matchRows = computed(() =>
    this.matches().map((match) => {
      const scheduledDate = parseLocalDateTime(match.scheduledAt);
      return {
        id: match.id,
        groupId: match.groupId,
        scheduledAtLabel: `${formatShortWeekdayName(scheduledDate)}, ${formatDayAndMonth(scheduledDate)} - ${formatTimeOfDay(scheduledDate)}`,
        location: match.location,
        status: match.status,
        confirmedLabel: `${match.confirmedCount}/${match.slots} confirmados`,
      };
    }),
  );
}
