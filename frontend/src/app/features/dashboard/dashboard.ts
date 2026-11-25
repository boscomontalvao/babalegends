import { Component, inject } from '@angular/core';

import { Icon } from '../../shared/icon/icon';
import { NextMatchCard } from '../matches/components/next-match-card';
import { OverdueMatches } from '../matches/components/overdue-matches';
import { RecentMatches } from '../matches/components/recent-matches';
import { StatCard } from './components/stat-card';
import { DashboardFacade } from './dashboard.facade';

/** The group dashboard: next match, attendance and the latest matches. */
@Component({
  selector: 'app-dashboard',
  imports: [Icon, NextMatchCard, OverdueMatches, RecentMatches, StatCard],
  templateUrl: './dashboard.html',
  providers: [DashboardFacade],
})
export class Dashboard {
  protected readonly dashboardFacade = inject(DashboardFacade);
}
