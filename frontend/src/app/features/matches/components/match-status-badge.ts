import { Component, computed, input } from '@angular/core';

import { MatchStatus } from 'app/features/matches/data-access/match.model';

interface MatchStatusBadgeStyle {
  label: string;
  badgeClasses: string;
  dotClasses: string;
}

@Component({
  selector: 'app-match-status-badge',
  template: `
    <span class="size-1.5 rounded-full" [class]="badgeStyle().dotClasses" aria-hidden="true"></span>
    {{ badgeStyle().label }}
  `,
  host: {
    '[class]': 'badgeClasses()',
  },
})
export class MatchStatusBadge {
  private readonly STATUS_BADGE_STYLES: Record<MatchStatus, MatchStatusBadgeStyle> = {
    SCHEDULED: {
      label: 'Agendada',
      badgeClasses: 'border-info/30 bg-info/10 text-info',
      dotClasses: 'bg-info',
    },
    COMPLETED: {
      label: 'Concluída',
      badgeClasses: 'border-success/30 bg-success/15 text-success',
      dotClasses: 'bg-success',
    },
    CANCELLED: {
      label: 'Cancelada',
      badgeClasses: 'border-danger/20 bg-danger/10 text-danger',
      dotClasses: 'bg-danger',
    },
  };

  public readonly status = input.required<MatchStatus>();

  protected readonly badgeStyle = computed(() => this.STATUS_BADGE_STYLES[this.status()]);
  protected readonly badgeClasses = computed(
    () =>
      `inline-flex items-center gap-1.5 rounded-full border px-[11px] py-[5px] font-display font-semibold tracking-ui ${this.badgeStyle().badgeClasses}`,
  );
}
