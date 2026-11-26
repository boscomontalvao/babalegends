import {
  Component,
  computed,
  DestroyRef,
  effect,
  inject,
  linkedSignal,
  signal,
  viewChild,
} from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { toApiError } from '../../../core/http/api-error';
import { BreadcrumbLabelStore } from '../../../core/router/breadcrumb-label.store';
import { findRouteParam, routeSignal } from '../../../core/router/route-state';
import { Icon } from '../../../shared/icon/icon';
import { NotFound } from '../../../shared/not-found/not-found';
import {
  formatDayAndMonth,
  formatShortWeekdayName,
  formatTimeOfDay,
  formatWeekDayName,
  parseLocalDateTime,
} from '../../../shared/utils/local-date-time';
import { CurrentGroup } from '../../groups/data-access/current-group';
import { ConfirmMatchStatusDialog } from '../components/confirm-match-status-dialog';
import { EditMatchDialog } from '../components/edit-match-dialog';
import { MatchesApi } from '../data-access/matches.api';
import { Team } from '../data-access/team.model';
import { DrawnTeamsCard } from './components/drawn-teams-card';
import { MatchAttendanceTable } from './components/match-attendance-table';
import { MatchTeamDrawPanel } from './components/match-team-draw-panel';
import { formatVotingOpenBanner } from './match-detail-text';

@Component({
  selector: 'app-match-detail',
  imports: [
    ConfirmMatchStatusDialog,
    DrawnTeamsCard,
    EditMatchDialog,
    Icon,
    MatchAttendanceTable,
    MatchTeamDrawPanel,
    NotFound,
    RouterLink,
  ],
  templateUrl: './match-detail.html',
})
export class MatchDetail {
  private readonly CLOCK_REFRESH_MS = 60_000;

  private readonly currentGroup = inject(CurrentGroup);
  private readonly matchesApi = inject(MatchesApi);
  private readonly breadcrumbLabelStore = inject(BreadcrumbLabelStore);
  private readonly destroyRef = inject(DestroyRef);
  private readonly editMatchDialog = viewChild(EditMatchDialog);
  private readonly confirmMatchStatusDialog = viewChild(ConfirmMatchStatusDialog);

  private readonly matchId = routeSignal((root) => findRouteParam(root, 'matchId'));
  protected readonly group = this.currentGroup.group;
  protected readonly currentDate = signal(new Date());

  private readonly detailMatchResource = rxResource({
    params: () => this.matchId(),
    stream: ({ params }) => this.matchesApi.getMatchDetail(params),
  });

  private readonly matchTeamsResource = rxResource({
    params: () => this.matchId(),
    stream: ({ params }) => this.matchesApi.getMatchTeams(params),
  });

  protected readonly matchDetail = computed(() =>
    this.detailMatchResource.hasValue() ? this.detailMatchResource.value() : undefined,
  );
  private readonly match = computed(() => this.matchDetail()?.match);

  private readonly completedMatchId = computed(() => {
    const currentMatch = this.match();
    return currentMatch?.status === 'COMPLETED' ? currentMatch.id : undefined;
  });

  private readonly votingStatusResource = rxResource({
    params: () => this.completedMatchId(),
    stream: ({ params }) => this.matchesApi.getMyVotingStatus(params),
  });

  protected readonly teams = linkedSignal<Team[], Team[]>({
    source: () => (this.matchTeamsResource.hasValue() ? this.matchTeamsResource.value() : []),
    computation: (loadedTeams) => loadedTeams,
  });

  protected readonly notFound = computed(() => {
    const detailError = this.detailMatchResource.error();
    if (detailError && toApiError(detailError).status === 404) {
      return true;
    }
    const loadedMatch = this.match();
    const activeGroupId = this.group()?.id;
    return Boolean(loadedMatch && activeGroupId && loadedMatch.groupId !== activeGroupId);
  });

  protected readonly loadError = computed(() => {
    if (this.notFound()) {
      return undefined;
    }
    return this.detailMatchResource.error() ?? this.matchTeamsResource.error();
  });

  protected readonly isLoading = computed(
    () =>
      !this.notFound() &&
      this.matchDetail() === undefined &&
      (this.detailMatchResource.isLoading() || this.matchTeamsResource.isLoading()),
  );

  protected readonly matchHeadingLabel = computed(() => {
    const currentMatch = this.match();
    if (!currentMatch) {
      return '';
    }
    const scheduledDate = parseLocalDateTime(currentMatch.scheduledAt);
    return `${formatWeekDayName(scheduledDate)}, ${formatDayAndMonth(scheduledDate)} · ${formatTimeOfDay(scheduledDate)}`;
  });

  private readonly breadcrumbDateLabel = computed(() => {
    const currentMatch = this.match();
    if (!currentMatch || this.notFound()) {
      return undefined;
    }
    const scheduledDate = parseLocalDateTime(currentMatch.scheduledAt);
    return `${formatShortWeekdayName(scheduledDate)}, ${formatDayAndMonth(scheduledDate)}`;
  });

  protected readonly votingBannerText = computed(() => {
    if (this.match()?.status !== 'COMPLETED' || !this.votingStatusResource.hasValue()) {
      return undefined;
    }
    const votingStatus = this.votingStatusResource.value();
    return formatVotingOpenBanner(
      votingStatus.open,
      votingStatus.votingClosesAt,
      this.currentDate(),
    );
  });

  protected readonly showOrganizerControls = computed(
    () => this.match()?.status === 'SCHEDULED' && this.currentGroup.canScheduleMatches(),
  );
  protected readonly showTeamDrawPanel = computed(
    () => this.match()?.status === 'SCHEDULED' && this.currentGroup.isAdmin(),
  );
  protected readonly showDrawnTeamsSection = computed(
    () =>
      this.teams().length > 0 ||
      (this.match()?.status === 'SCHEDULED' && !this.showTeamDrawPanel()),
  );

  protected readonly isDrawingTeams = signal(false);
  protected readonly drawErrorMessage = signal('');

  public constructor() {
    effect(() => {
      this.breadcrumbLabelStore.setLeafLabel(this.breadcrumbDateLabel());
    });

    const timerId = setInterval(() => {
      this.currentDate.set(new Date());
    }, this.CLOCK_REFRESH_MS);

    this.destroyRef.onDestroy(() => {
      clearInterval(timerId);
      this.breadcrumbLabelStore.clearLeafLabel();
    });
  }

  protected reloadMatch(): void {
    this.drawErrorMessage.set('');
    this.detailMatchResource.reload();
    this.matchTeamsResource.reload();
    if (this.completedMatchId()) {
      this.votingStatusResource.reload();
    }
  }

  protected openEditMatchDialog(): void {
    this.editMatchDialog()?.openDialog();
  }

  protected openCompleteMatchDialog(): void {
    const currentMatchId = this.match()?.id;
    if (currentMatchId) {
      this.confirmMatchStatusDialog()?.openDialog(currentMatchId, 'complete');
    }
  }

  protected openCancelMatchDialog(): void {
    const currentMatchId = this.match()?.id;
    if (currentMatchId) {
      this.confirmMatchStatusDialog()?.openDialog(currentMatchId, 'cancel');
    }
  }

  protected async drawMatchTeams(teamCount: number): Promise<void> {
    const currentMatchId = this.matchId();
    if (!currentMatchId || this.isDrawingTeams()) {
      return;
    }

    this.isDrawingTeams.set(true);
    this.drawErrorMessage.set('');
    try {
      const drawnTeams = await firstValueFrom(this.matchesApi.drawTeams(currentMatchId, teamCount));
      this.teams.set(drawnTeams);
    } catch (error) {
      const apiError = toApiError(error);
      this.drawErrorMessage.set(apiError.message);
      if (apiError.status === 409) {
        this.detailMatchResource.reload();
        this.matchTeamsResource.reload();
      }
    } finally {
      this.isDrawingTeams.set(false);
    }
  }
}
