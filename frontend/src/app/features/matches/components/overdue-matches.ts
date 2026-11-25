import { Component, computed, inject, input, output, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { toApiError } from '../../../core/http/api-error';
import { Icon } from '../../../shared/icon/icon';
import {
  formatDayAndMonth,
  formatShortWeekdayName,
  formatTimeOfDay,
  parseLocalDateTime,
} from '../../../shared/utils/local-date-time';
import { Match } from '../data-access/match.model';
import { MatchesApi } from '../data-access/matches.api';

type OverdueMatchAction = 'complete' | 'cancel';

/**
 * Scheduled matches whose start time has already passed. Organizers can complete them (opening
 * post-match voting) or cancel them; regular members see that resolution is pending.
 */
@Component({
  selector: 'app-overdue-matches',
  imports: [Icon],
  templateUrl: './overdue-matches.html',
  host: {
    class: 'flex flex-col gap-4 rounded-2xl border border-warning/30 bg-surface p-[25px]',
  },
})
export class OverdueMatches {
  public readonly matches = input.required<Match[]>();
  public readonly canScheduleMatches = input(false);
  public readonly matchResolved = output<void>();

  private readonly matchesApi = inject(MatchesApi);

  protected readonly pendingAction = signal<{
    matchId: string;
    action: OverdueMatchAction;
  } | null>(null);
  protected readonly errorMessage = signal('');

  protected readonly matchItems = computed(() =>
    this.matches().map((match) => {
      const scheduledDate = parseLocalDateTime(match.scheduledAt);
      return {
        id: match.id,
        scheduledAtLabel: `${formatShortWeekdayName(scheduledDate)}, ${formatDayAndMonth(scheduledDate)} · ${formatTimeOfDay(scheduledDate)}`,
        location: match.location,
        confirmedLabel: `${match.confirmedCount}/${match.slots} confirmados`,
      };
    }),
  );

  protected isCompletingMatch(matchId: string): boolean {
    const activeAction = this.pendingAction();
    return activeAction?.matchId === matchId && activeAction.action === 'complete';
  }

  protected isCancellingMatch(matchId: string): boolean {
    const activeAction = this.pendingAction();
    return activeAction?.matchId === matchId && activeAction.action === 'cancel';
  }

  protected async completeMatch(matchId: string): Promise<void> {
    await this.resolveMatch(matchId, 'complete');
  }

  protected async cancelMatch(matchId: string): Promise<void> {
    await this.resolveMatch(matchId, 'cancel');
  }

  private async resolveMatch(matchId: string, action: OverdueMatchAction): Promise<void> {
    this.pendingAction.set({ matchId, action });
    this.errorMessage.set('');
    try {
      const request$ =
        action === 'complete'
          ? this.matchesApi.completeMatch(matchId)
          : this.matchesApi.cancelMatch(matchId);
      await firstValueFrom(request$);
      this.matchResolved.emit();
    } catch (error) {
      this.errorMessage.set(toApiError(error).message);
    } finally {
      this.pendingAction.set(null);
    }
  }
}
