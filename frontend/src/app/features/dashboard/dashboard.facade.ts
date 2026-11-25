import { computed, DestroyRef, inject, Service, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';

import { CurrentUserStore } from '../../core/auth/current-user.store';
import { CurrentGroup } from '../groups/data-access/current-group';
import { Match } from '../matches/data-access/match.model';
import { MatchesApi } from '../matches/data-access/matches.api';
import {
  formatDayAndMonth,
  formatShortWeekdayName,
  formatTimeOfDay,
  isSameCalendarWeek,
  parseLocalDateTime,
} from '../../shared/utils/local-date-time';
import { formatTimeUntilMatch, getGreetingByHour } from './dashboard-text';


@Service({ autoProvided: false })
export class DashboardFacade {
  private readonly RECENT_MATCHES_LIMIT = 4;
  private readonly CLOCK_REFRESH_MS = 60_000;

  private readonly currentGroup = inject(CurrentGroup);
  private readonly currentUserStore = inject(CurrentUserStore);
  private readonly matchesApi = inject(MatchesApi);
  private readonly destroyRef = inject(DestroyRef);

  public readonly currentDate = signal(new Date());

  public readonly group = this.currentGroup.group;
  public readonly memberCount = this.currentGroup.memberCount;

  public readonly canDrawTeams = this.currentGroup.isAdmin;
  public readonly canScheduleMatches = this.currentGroup.canScheduleMatches;

  private readonly matchesResource = rxResource({
    params: () => this.group()?.id,
    stream: ({ params }) => this.matchesApi.listMatchesByGroup(params),
  });
  private readonly matches = computed<Match[]>(() =>
    this.matchesResource.hasValue() ? this.matchesResource.value() : [],
  );

  public readonly nextMatch = computed(() => {
    const nowMs = this.currentDate().getTime();
    return this.matches()
      .filter(
        (match) =>
          match.status === 'SCHEDULED' &&
          parseLocalDateTime(match.scheduledAt).getTime() > nowMs,
      )
      .sort((firstMatch, secondMatch) =>
        firstMatch.scheduledAt.localeCompare(secondMatch.scheduledAt),
      )
      .at(0);
  });
  public readonly overdueMatches = computed(() => {
    const nowMs = this.currentDate().getTime();
    return this.matches()
      .filter(
        (match) =>
          match.status === 'SCHEDULED' &&
          parseLocalDateTime(match.scheduledAt).getTime() <= nowMs,
      )
      .sort((firstMatch, secondMatch) =>
        secondMatch.scheduledAt.localeCompare(firstMatch.scheduledAt),
      );
  });
  public readonly nextMatchDate = computed(() => {
    const match = this.nextMatch();
    return match ? parseLocalDateTime(match.scheduledAt) : undefined;
  });
  public readonly nextMatchScheduleLabel = computed(() => {
    const matchDate = this.nextMatchDate();
    if (!matchDate) {
      return undefined;
    }
    if (isSameCalendarWeek(matchDate, this.currentDate())) {
      return `${formatShortWeekdayName(matchDate)}, ${formatTimeOfDay(matchDate)}`;
    }
    return `${formatShortWeekdayName(matchDate)}, ${formatDayAndMonth(matchDate)} · ${formatTimeOfDay(matchDate)}`;
  });
  public readonly nextMatchCountdown = computed(() => {
    const matchDate = this.nextMatchDate();
    return matchDate ? formatTimeUntilMatch(matchDate, this.currentDate()) : undefined;
  });
  public readonly nextMatchFill = computed(() => {
    const match = this.nextMatch();
    if (!match) {
      return undefined;
    }
    const { confirmedCount: confirmed, slots } = match;
    return {
      confirmed,
      slots,
      missing: Math.max(0, slots - confirmed),
      percent: slots > 0 ? Math.min(100, Math.round((confirmed * 100) / slots)) : 0,
    };
  });

  public readonly recentMatches = computed(() =>
    this.matches()
      .filter((match) => match.status !== 'SCHEDULED')
      .sort((firstMatch, secondMatch) =>
        secondMatch.scheduledAt.localeCompare(firstMatch.scheduledAt),
      )
      .slice(0, this.RECENT_MATCHES_LIMIT),
  );

  private readonly detailMatchResource = rxResource({
    params: () => this.nextMatch()?.id,
    stream: ({ params }) => this.matchesApi.getMatchDetail(params),
  });

  public readonly nextMatchDetail = computed(() =>
    this.detailMatchResource.hasValue() ? this.detailMatchResource.value() : undefined,
  );

  public readonly greeting = computed(() => getGreetingByHour(this.currentDate().getHours()));
  public readonly firstName = computed(
    () => this.currentUserStore.user()?.name.trim().split(/\s+/)[0],
  );

  public readonly isLoading = computed(
    () => this.matchesResource.isLoading() || this.detailMatchResource.isLoading(),
  );
  public readonly error = computed(() => this.matchesResource.error() ?? this.detailMatchResource.error());

  public constructor() {
    const timerId = setInterval(() => {
      this.currentDate.set(new Date());
    }, this.CLOCK_REFRESH_MS);
    this.destroyRef.onDestroy(() => clearInterval(timerId));
  }

  public reloadDashboard(): void {
    this.matchesResource.reload();
    this.detailMatchResource.reload();
  }
}
