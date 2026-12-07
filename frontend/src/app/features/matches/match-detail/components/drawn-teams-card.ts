import { Component, computed, input, output } from '@angular/core';

import { Avatar } from 'app/shared/avatar/avatar';
import { Icon } from 'app/shared/icon/icon';
import { CardTier } from 'app/shared/player-card/card.model';
import { resolveCardTier } from 'app/shared/player-card/card-tier';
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
  private readonly OVERALL_BADGE_CLASSES: Record<CardTier, string> = {
    BRONZE:
      'rounded-sm bg-bronze px-2 py-0.5 font-display text-xs leading-4 font-bold tracking-ui text-on-primary tabular-nums',
    SILVER:
      'rounded-sm bg-silver px-2 py-0.5 font-display text-xs leading-4 font-bold tracking-ui text-on-primary shadow-2xs tabular-nums',
    GOLD: 'rounded-sm bg-gold px-2 py-0.5 font-display text-xs leading-4 font-bold tracking-ui text-on-gold shadow-2xs tabular-nums',
    LEGENDARY:
      'rounded-sm bg-linear-135 from-legendary-cyan via-legendary-purple-light to-gold-card-light px-2 py-0.5 font-display text-xs leading-4 font-bold tracking-ui text-on-primary shadow-2xs tabular-nums',
  };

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
  public readonly canDeleteTeams = input(false);

  public readonly deleteTeamsRequested = output<void>();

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

  protected getOverallBadgeClasses(overall: number): string {
    return this.OVERALL_BADGE_CLASSES[resolveCardTier(overall)];
  }

  protected requestDeleteTeams(): void {
    this.deleteTeamsRequested.emit();
  }
}
