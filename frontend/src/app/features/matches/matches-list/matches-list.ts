import { Component, computed, DestroyRef, inject, signal, viewChild } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { Icon } from 'app/shared/icon/icon';
import {
  formatAbbreviatedWeekdayName,
  formatDayAndMonth,
  formatTimeOfDay,
  parseLocalDateTime,
} from 'app/shared/utils/local-date-time';
import { CurrentGroup } from 'app/features/groups/data-access/current-group';
import { ConfirmMatchStatusDialog } from 'app/features/matches/components/confirm-match-status-dialog';
import { EditMatchDialog } from 'app/features/matches/components/edit-match-dialog';
import { ScheduleMatchDialog } from 'app/features/matches/components/schedule-match-dialog';
import { Match, MatchStatus } from 'app/features/matches/data-access/match.model';
import { MatchesApi } from 'app/features/matches/data-access/matches.api';

type MatchListFilter = 'ALL' | MatchStatus;
type ScheduleSortDirection = 'asc' | 'desc';

interface MatchFilterTab {
  key: MatchListFilter;
  label: string;
  count: number;
}

interface MatchRowStatusStyle {
  label: string;
  pillClasses: string;
  dotClasses: string;
  progressBarClass: string;
}

@Component({
  selector: 'app-matches-list',
  imports: [
    ConfirmMatchStatusDialog,
    EditMatchDialog,
    Icon,
    RouterLink,
    ScheduleMatchDialog,
  ],
  templateUrl: './matches-list.html',
  host: {
    '(document:click)': 'handleDocumentClick($event)',
    '(document:keydown.escape)': 'closeActionsMenu()',
  },
})
export class MatchesList {
  private readonly CLOCK_REFRESH_MS = 60_000;
  private readonly STATUS_STYLES: Record<MatchStatus, MatchRowStatusStyle> = {
    SCHEDULED: {
      label: 'Agendada',
      pillClasses: 'bg-info/15 text-info',
      dotClasses: 'bg-info',
      progressBarClass: 'bg-success',
    },
    COMPLETED: {
      label: 'Concluída',
      pillClasses: 'bg-success/15 text-success',
      dotClasses: 'bg-success',
      progressBarClass: 'bg-success',
    },
    CANCELLED: {
      label: 'Cancelada',
      pillClasses: 'bg-danger/15 text-danger',
      dotClasses: 'bg-danger',
      progressBarClass: 'bg-danger',
    },
  };

  private readonly currentGroup = inject(CurrentGroup);
  private readonly matchesApi = inject(MatchesApi);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  private readonly scheduleMatchDialog = viewChild(ScheduleMatchDialog);
  private readonly editMatchDialog = viewChild(EditMatchDialog);
  private readonly confirmMatchStatusDialog = viewChild(ConfirmMatchStatusDialog);

  protected readonly group = this.currentGroup.group;
  protected readonly canScheduleMatches = this.currentGroup.canScheduleMatches;
  protected readonly currentDate = signal(new Date());
  protected readonly selectedFilter = signal<MatchListFilter>(this.resolveInitialFilter());
  protected readonly scheduleSortDirection = signal<ScheduleSortDirection>('desc');
  protected readonly openMenuMatchId = signal<string | null>(null);

  protected readonly scheduleSortAriaValue = computed(() =>
    this.scheduleSortDirection() === 'asc' ? 'ascending' : 'descending',
  );
  protected readonly scheduleSortButtonLabel = computed(() =>
    this.scheduleSortDirection() === 'desc'
      ? 'Ordenar data e hora em ordem crescente'
      : 'Ordenar data e hora em ordem decrescente',
  );

  private readonly matchesResource = rxResource({
    params: () => this.group()?.id,
    stream: ({ params }) => this.matchesApi.listMatchesByGroup(params),
  });

  protected readonly isLoading = computed(
    () => !this.matchesResource.hasValue() && this.matchesResource.isLoading(),
  );
  protected readonly loadError = computed(() => this.matchesResource.error());

  private readonly sortedMatches = computed<Match[]>(() => {
    const matches = this.matchesResource.hasValue() ? this.matchesResource.value() : [];
    const direction = this.scheduleSortDirection();
    return [...matches].sort((firstMatch, secondMatch) => {
      const comparison = firstMatch.scheduledAt.localeCompare(secondMatch.scheduledAt);
      if (comparison !== 0) {
        return direction === 'asc' ? comparison : -comparison;
      }
      return firstMatch.id.localeCompare(secondMatch.id);
    });
  });

  protected readonly filterTabs = computed<MatchFilterTab[]>(() => {
    const matches = this.matchesResource.hasValue() ? this.matchesResource.value() : [];
    let scheduledCount = 0;
    let completedCount = 0;
    let cancelledCount = 0;

    for (const match of matches) {
      if (match.status === 'SCHEDULED') {
        scheduledCount += 1;
      } else if (match.status === 'COMPLETED') {
        completedCount += 1;
      } else if (match.status === 'CANCELLED') {
        cancelledCount += 1;
      }
    }

    return [
      { key: 'ALL', label: 'Todas', count: matches.length },
      { key: 'SCHEDULED', label: 'Agendadas', count: scheduledCount },
      { key: 'COMPLETED', label: 'Concluídas', count: completedCount },
      { key: 'CANCELLED', label: 'Canceladas', count: cancelledCount },
    ];
  });

  protected readonly filteredMatchRows = computed(() => {
    const activeFilter = this.selectedFilter();
    const nowMs = this.currentDate().getTime();
    const canSchedule = this.canScheduleMatches();

    return this.sortedMatches()
      .filter((match) => activeFilter === 'ALL' || match.status === activeFilter)
      .map((match) => {
        const scheduledDate = parseLocalDateTime(match.scheduledAt);
        const statusStyle = this.STATUS_STYLES[match.status];
        const filledPercentage =
          match.slots > 0 ? Math.min(100, Math.round((match.confirmedCount * 100) / match.slots)) : 0;
        const canManageMatch = match.status === 'SCHEDULED' && canSchedule;

        return {
          match,
          id: match.id,
          groupId: match.groupId,
          location: match.location,
          scheduledAtLabel: `${formatAbbreviatedWeekdayName(scheduledDate)}, ${formatDayAndMonth(scheduledDate)} · ${formatTimeOfDay(scheduledDate)}`,
          slotsLabel: `${match.confirmedCount}/${match.slots}`,
          filledPercentage,
          progressBarClass: statusStyle.progressBarClass,
          statusLabel: statusStyle.label,
          statusPillClasses: statusStyle.pillClasses,
          statusDotClasses: statusStyle.dotClasses,
          canManageMatch,
          canCompleteMatch: canManageMatch && scheduledDate.getTime() <= nowMs,
        };
      });
  });

  protected readonly footerSummaryLabel = computed(() => {
    const visibleCount = this.filteredMatchRows().length;
    return visibleCount === 1
      ? 'Mostrando 1 partida'
      : `Mostrando ${visibleCount} partidas`;
  });

  protected readonly emptyStateCopy = computed(() => {
    const activeFilter = this.selectedFilter();
    const canSchedule = this.canScheduleMatches();

    switch (activeFilter) {
      case 'COMPLETED':
        return {
          title: 'Nenhuma partida concluída',
          subtitle: 'As partidas encerradas aparecerão aqui.',
          showScheduleCta: false,
        };
      case 'CANCELLED':
        return {
          title: 'Nenhuma partida cancelada',
          subtitle: 'Nenhuma partida do grupo foi cancelada.',
          showScheduleCta: false,
        };
      case 'SCHEDULED':
      case 'ALL':
        return {
          title: 'Nenhuma partida agendada',
          subtitle: canSchedule
            ? 'Agende o próximo baba do grupo.'
            : 'Quando uma nova partida for marcada, ela aparece aqui.',
          showScheduleCta: canSchedule,
        };
    }
  });

  public constructor() {
    const timerId = setInterval(() => {
      this.currentDate.set(new Date());
    }, this.CLOCK_REFRESH_MS);
    this.destroyRef.onDestroy(() => clearInterval(timerId));
  }

  protected selectFilter(filter: MatchListFilter): void {
    this.selectedFilter.set(filter);
    this.closeActionsMenu();
  }

  protected toggleScheduleSortDirection(): void {
    this.scheduleSortDirection.update((currentDirection) =>
      currentDirection === 'desc' ? 'asc' : 'desc',
    );
    this.closeActionsMenu();
  }

  protected toggleActionsMenu(matchId: string, event: Event): void {
    event.stopPropagation();
    this.openMenuMatchId.update((currentMatchId) =>
      currentMatchId === matchId ? null : matchId,
    );
  }

  protected closeActionsMenu(): void {
    this.openMenuMatchId.set(null);
  }

  protected handleDocumentClick(event: Event): void {
    const clickedTarget = event.target;
    if (
      this.openMenuMatchId() !== null &&
      clickedTarget instanceof Element &&
      !clickedTarget.closest('[data-match-actions-menu]')
    ) {
      this.closeActionsMenu();
    }
  }

  protected openScheduleMatchDialog(): void {
    this.closeActionsMenu();
    this.scheduleMatchDialog()?.openDialog();
  }

  protected openEditMatchDialog(match: Match): void {
    this.closeActionsMenu();
    this.editMatchDialog()?.openDialog(match);
  }

  protected openCompleteMatchDialog(matchId: string): void {
    this.closeActionsMenu();
    this.confirmMatchStatusDialog()?.openDialog(matchId, 'complete');
  }

  protected openCancelMatchDialog(matchId: string): void {
    this.closeActionsMenu();
    this.confirmMatchStatusDialog()?.openDialog(matchId, 'cancel');
  }

  protected handleMatchScheduled(): void {
    const currentFilter = this.selectedFilter();
    if (currentFilter === 'COMPLETED' || currentFilter === 'CANCELLED') {
      this.selectedFilter.set('ALL');
    }
    this.reloadMatches();
  }

  protected reloadMatches(): void {
    this.matchesResource.reload();
  }

  private resolveInitialFilter(): MatchListFilter {
    const statusParam = this.route.snapshot.queryParamMap.get('status');
    if (
      statusParam === 'ALL' ||
      statusParam === 'SCHEDULED' ||
      statusParam === 'COMPLETED' ||
      statusParam === 'CANCELLED'
    ) {
      return statusParam;
    }
    return 'ALL';
  }
}
