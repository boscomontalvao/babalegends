import { Component, computed, DestroyRef, inject, signal, viewChild } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { CurrentUserStore } from 'app/core/auth/current-user.store';
import { Icon } from 'app/shared/icon/icon';
import {
  formatDayAndMonth,
  formatShortWeekdayName,
  formatTimeOfDay,
  isSameCalendarWeek,
  parseLocalDateTime,
} from 'app/shared/utils/local-date-time';
import { AddMemberDialog } from 'app/features/groups/components/add-member-dialog';
import { CurrentGroup } from 'app/features/groups/data-access/current-group';
import { NextMatchCard } from 'app/features/matches/components/next-match-card';
import { OverdueMatches } from 'app/features/matches/components/overdue-matches';
import { RecentMatches } from 'app/features/matches/components/recent-matches';
import { ScheduleMatchDialog } from 'app/features/matches/components/schedule-match-dialog';
import { Match } from 'app/features/matches/data-access/match.model';
import { MatchesApi } from 'app/features/matches/data-access/matches.api';
import { StatCard } from 'app/features/dashboard/components/stat-card';
import { formatTimeUntilMatch, getGreetingByHour } from 'app/features/dashboard/dashboard-text';

/** The group dashboard: next match, attendance and the latest matches. */
@Component({
  selector: 'app-dashboard',
  imports: [
    AddMemberDialog,
    Icon,
    NextMatchCard,
    OverdueMatches,
    RecentMatches,
    RouterLink,
    ScheduleMatchDialog,
    StatCard,
  ],
  templateUrl: './dashboard.html',
})
export class Dashboard {
  private readonly RECENT_MATCHES_LIMIT = 4;
  private readonly CLOCK_REFRESH_MS = 60_000;

  private readonly currentGroup = inject(CurrentGroup);
  private readonly currentUserStore = inject(CurrentUserStore);
  private readonly matchesApi = inject(MatchesApi);
  private readonly destroyRef = inject(DestroyRef);

  private readonly addMemberDialog = viewChild(AddMemberDialog);
  private readonly scheduleMatchDialog = viewChild(ScheduleMatchDialog);

  protected readonly currentDate = signal(new Date());

  protected readonly group = this.currentGroup.group;
  protected readonly memberCount = this.currentGroup.memberCount;

  protected readonly canDrawTeams = this.currentGroup.isAdmin;
  protected readonly canManageMembers = this.currentGroup.isAdmin;
  protected readonly canScheduleMatches = this.currentGroup.canScheduleMatches;

  private readonly matchesResource = rxResource({
    params: () => this.group()?.id,
    stream: ({ params }) => this.matchesApi.listMatchesByGroup(params),
  });
  private readonly matches = computed<Match[]>(() =>
    this.matchesResource.hasValue() ? this.matchesResource.value() : [],
  );

  protected readonly nextMatch = computed(() => {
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

  protected readonly overdueMatches = computed(() => {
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

  private readonly nextMatchDate = computed(() => {
    const match = this.nextMatch();
    return match ? parseLocalDateTime(match.scheduledAt) : undefined;
  });

  protected readonly nextMatchScheduleLabel = computed(() => {
    const matchDate = this.nextMatchDate();
    if (!matchDate) {
      return undefined;
    }
    if (isSameCalendarWeek(matchDate, this.currentDate())) {
      return `${formatShortWeekdayName(matchDate)}, ${formatTimeOfDay(matchDate)}`;
    }
    return `${formatShortWeekdayName(matchDate)}, ${formatDayAndMonth(matchDate)} · ${formatTimeOfDay(matchDate)}`;
  });

  protected readonly nextMatchCountdown = computed(() => {
    const matchDate = this.nextMatchDate();
    return matchDate ? formatTimeUntilMatch(matchDate, this.currentDate()) : undefined;
  });

  protected readonly nextMatchFill = computed(() => {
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

  protected readonly recentMatches = computed(() =>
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

  protected readonly nextMatchDetail = computed(() =>
    this.detailMatchResource.hasValue() ? this.detailMatchResource.value() : undefined,
  );

  protected readonly greeting = computed(() => getGreetingByHour(this.currentDate().getHours()));
  protected readonly firstName = computed(
    () => this.currentUserStore.user()?.name.trim().split(/\s+/)[0],
  );

  protected readonly isLoading = computed(
    () => this.matchesResource.isLoading() || this.detailMatchResource.isLoading(),
  );
  protected readonly error = computed(
    () => this.matchesResource.error() ?? this.detailMatchResource.error(),
  );

  public constructor() {
    const timerId = setInterval(() => {
      this.currentDate.set(new Date());
    }, this.CLOCK_REFRESH_MS);
    this.destroyRef.onDestroy(() => clearInterval(timerId));
  }

  protected reloadDashboard(): void {
    this.matchesResource.reload();
    this.detailMatchResource.reload();
  }

  protected reloadMembersAndDashboard(): void {
    this.currentGroup.reloadGroupMembers();
    this.reloadDashboard();
  }

  protected openAddMemberDialog(): void {
    this.addMemberDialog()?.openDialog();
  }

  protected openScheduleMatchDialog(): void {
    this.scheduleMatchDialog()?.openDialog();
  }
}
