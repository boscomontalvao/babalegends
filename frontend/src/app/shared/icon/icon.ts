import { Component, computed, input } from '@angular/core';

export type IconName =
  | 'alert-circle-sm'
  | 'arrow-left'
  | 'ball'
  | 'calendar'
  | 'calendar-danger'
  | 'calendar-dark'
  | 'calendar-dark-sm'
  | 'calendar-input'
  | 'calendar-muted'
  | 'check'
  | 'check-circle'
  | 'check-circle-sm'
  | 'chevron-right'
  | 'chevrons-up-down'
  | 'clock'
  | 'clock-danger'
  | 'clock-muted'
  | 'close'
  | 'close-sm'
  | 'dashboard'
  | 'edit'
  | 'group'
  | 'history'
  | 'info'
  | 'logout'
  | 'mail'
  | 'mail-danger'
  | 'minus'
  | 'minus-sm'
  | 'pin'
  | 'pin-danger'
  | 'pin-input'
  | 'pin-muted'
  | 'pin-primary'
  | 'plus'
  | 'plus-sm'
  | 'shuffle'
  | 'shuffle-dark'
  | 'shuffle-muted'
  | 'teams'
  | 'user'
  | 'user-plus'
  | 'warning'
  | 'x-circle';

/** Decorative icon. Whatever it means must also be said in text, or in the label of its button. */
@Component({
  selector: 'app-icon',
  template: `<img
    [src]="iconPath()"
    [attr.width]="iconDimensions()[0]"
    [attr.height]="iconDimensions()[1]"
    alt=""
  />`,
  host: { class: 'inline-flex shrink-0', 'aria-hidden': 'true' },
})
export class Icon {
  /** Intrinsic size of each SVG in `public/icons` (exported from Figma, colors included). */
  private readonly ICON_SIZES: Record<IconName, readonly [width: number, height: number]> = {
    'alert-circle-sm': [13.3333, 13.3333],
    'arrow-left': [13.3333, 13.3333],
    ball: [18.3333, 18.3333],
    calendar: [16.5, 18.3333],
    'calendar-danger': [15, 16.6667],
    'calendar-dark': [15, 16.6667],
    'calendar-dark-sm': [13.5, 15],
    'calendar-input': [15, 16.6667],
    'calendar-muted': [13.5, 15],
    check: [9.50833, 7.01458],
    'check-circle': [15, 15],
    'check-circle-sm': [13.3333, 13.3333],
    'chevron-right': [4.31667, 7],
    'chevrons-up-down': [7.5, 14.9167],
    clock: [16.6667, 16.6667],
    'clock-danger': [16.6667, 16.6667],
    'clock-muted': [15, 15],
    close: [14, 14],
    'close-sm': [11.6667, 11.6667],
    dashboard: [15, 15],
    edit: [13.5, 13.5],
    group: [20.1667, 14.6667],
    history: [15, 15],
    info: [16.6667, 16.6667],
    logout: [13.5, 18.5],
    mail: [18.3333, 14.6667],
    'mail-danger': [18.3333, 14.6667],
    minus: [11.6667, 1.66667],
    'minus-sm': [10.5, 1.5],
    pin: [9.33333, 13.3333],
    'pin-danger': [13.3333, 16.6667],
    'pin-input': [13.3333, 16.6667],
    'pin-muted': [12, 15],
    'pin-primary': [12, 15],
    plus: [11.6667, 11.6667],
    'plus-sm': [10.5, 10.5],
    shuffle: [14.6667, 14.6667],
    'shuffle-dark': [13.3333, 13.3333],
    'shuffle-muted': [13.3333, 13.3333],
    teams: [22, 11],
    user: [12, 12],
    'user-plus': [18.3333, 13.3333],
    warning: [18.3333, 17.8333],
    'x-circle': [15, 15],
  };

  public readonly name = input.required<IconName>();

  protected readonly iconPath = computed(() => `icons/${this.name()}.svg`);
  protected readonly iconDimensions = computed(() => this.ICON_SIZES[this.name()]);
}
