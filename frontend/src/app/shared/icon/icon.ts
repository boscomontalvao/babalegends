import { NgOptimizedImage } from '@angular/common';
import { Component, computed, input } from '@angular/core';

export type IconName =
  | 'arrow-left'
  | 'ball'
  | 'calendar'
  | 'check'
  | 'check-circle'
  | 'check-circle-sm'
  | 'chevron-right'
  | 'chevrons-up-down'
  | 'dashboard'
  | 'edit'
  | 'group'
  | 'history'
  | 'info'
  | 'logout'
  | 'pin'
  | 'pin-primary'
  | 'shuffle'
  | 'shuffle-dark'
  | 'shuffle-muted'
  | 'teams'
  | 'user'
  | 'warning'
  | 'x-circle';

/** Decorative icon. Whatever it means must also be said in text, or in the label of its button. */
@Component({
  selector: 'app-icon',
  imports: [NgOptimizedImage],
  template: `<img [ngSrc]="iconPath()" [width]="iconDimensions()[0]" [height]="iconDimensions()[1]" alt="" />`,
  host: { class: 'inline-flex shrink-0', 'aria-hidden': 'true' },
})
export class Icon {
  /** Intrinsic size of each SVG in `public/icons` (exported from Figma, colors included). */
  private readonly ICON_SIZES: Record<IconName, readonly [width: number, height: number]> = {
    'arrow-left': [13.3333, 13.3333],
    ball: [18.3333, 18.3333],
    calendar: [16.5, 18.3333],
    check: [9.50833, 7.01458],
    'check-circle': [15, 15],
    'check-circle-sm': [13.3333, 13.3333],
    'chevron-right': [4.31667, 7],
    'chevrons-up-down': [7.5, 14.9167],
    dashboard: [15, 15],
    edit: [13.5, 13.5],
    group: [20.1667, 14.6667],
    history: [15, 15],
    info: [16.6667, 16.6667],
    logout: [13.5, 18.5],
    pin: [9.33333, 13.3333],
    'pin-primary': [12, 15],
    shuffle: [14.6667, 14.6667],
    'shuffle-dark': [13.3333, 13.3333],
    'shuffle-muted': [13.3333, 13.3333],
    teams: [22, 11],
    user: [12, 12],
    warning: [18.3333, 17.8333],
    'x-circle': [15, 15],
  };

  public readonly name = input.required<IconName>();

  protected readonly iconPath = computed(() => `icons/${this.name()}.svg`);
  protected readonly iconDimensions = computed(() => this.ICON_SIZES[this.name()]);
}
