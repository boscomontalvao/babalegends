import { Component, input } from '@angular/core';

import { Icon, IconName } from '../../../shared/icon/icon';

/**
 * A KPI card: label and icon on top, the value in the body (projected) and an optional footer line
 * (projected with the `footer` attribute).
 */
@Component({
  selector: 'app-stat-card',
  imports: [Icon],
  template: `
    <div class="flex items-center justify-between pb-2">
      <h2 class="font-display font-semibold uppercase tracking-label text-text-muted">
        {{ label() }}
      </h2>
      <span class="flex size-10 items-center justify-center rounded-xl bg-surface-high">
        <app-icon [name]="icon()" />
      </span>
    </div>
    <div class="flex flex-1 flex-col justify-center gap-0.5">
      <ng-content />
    </div>
    <div class="mt-3 border-t border-border pt-[9px] text-xs tracking-ui text-text-muted">
      <ng-content select="[footer]" />
    </div>
  `,
  host: { class: 'flex flex-col rounded-2xl border border-border bg-surface p-[17px]' },
})
export class StatCard {
  public readonly label = input.required<string>();
  public readonly icon = input.required<IconName>();
}
