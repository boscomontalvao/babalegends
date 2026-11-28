import { Component, computed, input } from '@angular/core';

import { Avatar } from 'app/shared/avatar/avatar';
import { Icon } from 'app/shared/icon/icon';
import { MatchStatus } from 'app/features/matches/data-access/match.model';
import { Team } from 'app/features/matches/data-access/team.model';

@Component({
  selector: 'app-drawn-teams-card',
  imports: [Avatar, Icon],
  templateUrl: './drawn-teams-card.html',
  host: {
    class: 'flex flex-col gap-3 rounded-xl bg-surface-raised p-4 shadow-md',
  },
})
export class DrawnTeamsCard {
  private readonly GOLD_RATING_THRESHOLD = 70;
  private readonly STANDARD_RATING_THRESHOLD = 60;
  private readonly TEAM_STRIPE_CLASSES = [
    'bg-team-a',
    'bg-team-b',
    'bg-gold',
    'bg-primary',
    'bg-info',
    'bg-warning',
  ] as const;

  public readonly teams = input.required<Team[]>();
  public readonly matchStatus = input.required<MatchStatus>();

  protected readonly showBalancedBadge = computed(
    () => this.teams().length > 0 && this.matchStatus() === 'SCHEDULED',
  );
  protected readonly gridColumnsClasses = computed(() => {
    const count = this.teams().length;
    if (count >= 4) {
      return 'grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4';
    }
    if (count === 3) {
      return 'grid grid-cols-1 gap-4 md:grid-cols-3';
    }
    return 'grid grid-cols-1 gap-4 md:grid-cols-2';
  });

  protected getTeamStripeClasses(teamIndex: number): string {
    return this.TEAM_STRIPE_CLASSES[teamIndex % this.TEAM_STRIPE_CLASSES.length];
  }

  protected getRatingBadgeClasses(rating: number): string {
    if (rating >= this.GOLD_RATING_THRESHOLD) {
      return 'rounded-sm bg-gold px-2 py-0.5 font-display text-xs font-bold tracking-ui text-on-gold shadow-2xs';
    }
    if (rating >= this.STANDARD_RATING_THRESHOLD) {
      return 'rounded-sm bg-surface-elevated px-2 py-0.5 font-display text-xs font-bold tracking-ui text-text';
    }
    return 'rounded-sm bg-surface-elevated px-2 py-0.5 font-display text-xs font-bold tracking-ui text-text-muted';
  }
}
