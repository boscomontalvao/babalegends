import { Component, computed, input } from '@angular/core';

export type IconName =
  | 'alert-circle-danger'
  | 'alert-circle-sm'
  | 'arrow-left'
  | 'badge'
  | 'ball'
  | 'ball-md'
  | 'calendar'
  | 'calendar-danger'
  | 'calendar-dark'
  | 'calendar-dark-sm'
  | 'calendar-input'
  | 'calendar-muted'
  | 'calendar-empty'
  | 'card-muted'
  | 'card-primary'
  | 'check'
  | 'check-circle'
  | 'check-circle-sm'
  | 'check-dark'
  | 'chevron-down'
  | 'chevron-right'
  | 'chevron-right-md'
  | 'chevrons-up-down'
  | 'clock'
  | 'clock-danger'
  | 'clock-muted'
  | 'close'
  | 'close-md'
  | 'close-sm'
  | 'close-xs'
  | 'dashboard'
  | 'dashboard-muted'
  | 'dots-vertical-active'
  | 'dots-vertical-muted'
  | 'edit'
  | 'edit-card'
  | 'edit-light'
  | 'eye'
  | 'eye-md'
  | 'flag-muted'
  | 'flag-primary'
  | 'group'
  | 'history'
  | 'info'
  | 'info-muted'
  | 'lock-person'
  | 'lock-subtle'
  | 'logout'
  | 'logout-danger'
  | 'mail'
  | 'mail-danger'
  | 'member-card'
  | 'members-muted'
  | 'members-primary'
  | 'minus'
  | 'minus-sm'
  | 'more-vertical'
  | 'more-vertical-muted'
  | 'pin'
  | 'pin-danger'
  | 'pin-input'
  | 'pin-muted'
  | 'pin-primary'
  | 'plus'
  | 'plus-dark'
  | 'plus-sm'
  | 'settings-muted'
  | 'settings-primary'
  | 'shield-check'
  | 'shuffle'
  | 'shuffle-dark'
  | 'shuffle-muted'
  | 'sort-asc'
  | 'sort-desc'
  | 'teams'
  | 'trash-danger'
  | 'user'
  | 'user-muted'
  | 'user-plus'
  | 'user-remove'
  | 'warning'
  | 'warning-lg'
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
  private readonly ICON_SIZES: Record<IconName, readonly [width: number, height: number]> = {
    'alert-circle-danger': [16.6667, 16.6667],
    'alert-circle-sm': [13.3333, 13.3333],
    'arrow-left': [13.3333, 13.3333],
    badge: [15, 15],
    ball: [18.3333, 18.3333],
    'ball-md': [20, 20],
    calendar: [16.5, 18.3333],
    'calendar-danger': [15, 16.6667],
    'calendar-dark': [15, 16.6667],
    'calendar-dark-sm': [13.5, 15],
    'calendar-input': [15, 16.6667],
    'calendar-muted': [13.5, 15],
    'calendar-empty': [24, 26.6667],
    'card-muted': [24, 24],
    'card-primary': [16.6987, 15.8889],
    check: [9.50833, 7.01458],
    'check-circle': [15, 15],
    'check-circle-sm': [13.3333, 13.3333],
    'check-dark': [12.225, 9.01875],
    'chevron-down': [9, 5.55],
    'chevron-right': [4.31667, 7],
    'chevron-right-md': [6.16667, 10],
    'chevrons-up-down': [7.5, 14.9167],
    clock: [16.6667, 16.6667],
    'clock-danger': [16.6667, 16.6667],
    'clock-muted': [15, 15],
    close: [14, 14],
    'close-md': [20, 20],
    'close-sm': [11.6667, 11.6667],
    'close-xs': [10.5, 10.5],
    dashboard: [15, 15],
    'dashboard-muted': [15, 15],
    'dots-vertical-active': [20, 20],
    'dots-vertical-muted': [20, 20],
    edit: [13.5, 13.5],
    'edit-card': [16, 16],
    'edit-light': [16, 16],
    eye: [16.5, 11.25],
    'eye-md': [18.3333, 12.5],
    'flag-muted': [11.6667, 13.3333],
    'flag-primary': [11.6667, 13.3333],
    group: [20.1667, 14.6667],
    history: [15, 15],
    info: [16.6667, 16.6667],
    'info-muted': [16.6667, 16.6667],
    'lock-person': [14.25, 16.5],
    'lock-subtle': [12, 15.75],
    logout: [13.5, 18.5],
    'logout-danger': [13.5, 13.5],
    mail: [18.3333, 14.6667],
    'mail-danger': [18.3333, 14.6667],
    'member-card': [16, 16],
    'members-muted': [18.3333, 13.3333],
    'members-primary': [18.3333, 13.3333],
    minus: [11.6667, 1.66667],
    'minus-sm': [10.5, 1.5],
    'more-vertical': [3.33333, 13.3333],
    'more-vertical-muted': [3.33333, 13.3333],
    pin: [9.33333, 13.3333],
    'pin-danger': [13.3333, 16.6667],
    'pin-input': [13.3333, 16.6667],
    'pin-muted': [12, 15],
    'pin-primary': [12, 15],
    plus: [11.6667, 11.6667],
    'plus-dark': [16, 16],
    'plus-sm': [10.5, 10.5],
    'settings-muted': [16.75, 16.6667],
    'settings-primary': [16.75, 16.6667],
    'shield-check': [16, 16],
    shuffle: [14.6667, 14.6667],
    'shuffle-dark': [13.3333, 13.3333],
    'shuffle-muted': [13.3333, 13.3333],
    'sort-asc': [7.5, 14.9167],
    'sort-desc': [7.5, 14.9167],
    teams: [22, 11],
    'trash-danger': [12, 14],
    user: [12, 12],
    'user-muted': [12, 12],
    'user-plus': [18.3333, 13.3333],
    'user-remove': [16, 16],
    warning: [18.3333, 17.8333],
    'warning-lg': [22, 21],
    'x-circle': [15, 15],
  };

  public readonly name = input.required<IconName>();

  protected readonly iconPath = computed(() => `icons/${this.name()}.svg`);
  protected readonly iconDimensions = computed(() => this.ICON_SIZES[this.name()]);
}
