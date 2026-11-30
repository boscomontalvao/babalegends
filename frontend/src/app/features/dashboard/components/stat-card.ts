import { Component, input } from '@angular/core';

import { Icon, IconName } from 'app/shared/icon/icon';

/**
 * A KPI card: label and icon on top, the value in the body (projected) and an optional footer line
 * (projected with the `footer` attribute).
 */
@Component({
  selector: 'app-stat-card',
  imports: [Icon],
  templateUrl: './stat-card.html',
  host: { class: 'flex flex-col rounded-2xl border border-border bg-surface p-[17px]' },
})
export class StatCard {
  public readonly label = input.required<string>();
  public readonly icon = input.required<IconName>();
}
