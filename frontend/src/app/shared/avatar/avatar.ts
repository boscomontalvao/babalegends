import { NgOptimizedImage } from '@angular/common';
import { Component, computed, input } from '@angular/core';

import { getNameInitials } from 'app/shared/utils/initials';
import { Icon } from 'app/shared/icon/icon';

export type AvatarTone =
  | 'neutral'
  | 'elevated'
  | 'subtle'
  | 'success'
  | 'warning'
  | 'danger'
  | 'primary';

/**
 * Picture of a person. A `null` picture shows a placeholder: the initials, or a person icon.
 * The name is always written next to it, so the image itself is decorative.
 */
@Component({
  selector: 'app-avatar',
  imports: [NgOptimizedImage, Icon],
  template: `
    @if (picture(); as src) {
      <img class="size-full object-cover" [ngSrc]="src" [width]="size()" [height]="size()" alt="" />
    } @else if (placeholder() === 'icon') {
      <app-icon name="user" />
    } @else {
      <span [class]="initialsClasses()">{{ avatarInitials() }}</span>
    }
  `,
  host: {
    '[class]': 'avatarClasses()',
    '[style.width.px]': 'size()',
    '[style.height.px]': 'size()',
    'aria-hidden': 'true',
  },
})
export class Avatar {
  private readonly TONE_CLASSES: Record<AvatarTone, string> = {
    neutral: 'bg-surface-raised text-text',
    elevated: 'bg-surface-elevated text-text',
    subtle: 'bg-surface-muted text-text-muted',
    success: 'bg-surface border border-success/40 text-success',
    warning: 'bg-surface-high border border-warning/40 text-warning',
    danger: 'bg-surface-high border border-danger/20 text-danger',
    primary: 'bg-primary text-on-primary',
  };

  public readonly name = input.required<string>();
  public readonly picture = input<string | null>();
  public readonly size = input(36);
  public readonly shape = input<'circle' | 'square'>('square');
  public readonly placeholder = input<'initials' | 'icon'>('initials');
  public readonly tone = input<AvatarTone>('neutral');

  protected readonly avatarInitials = computed(() => getNameInitials(this.name()));
  protected readonly initialsClasses = computed(() =>
    this.size() < 32 || this.tone() === 'success'
      ? 'text-xs font-bold tracking-ui'
      : 'font-display text-base font-semibold tracking-ui',
  );
  protected readonly avatarClasses = computed(
    () =>
      `inline-flex shrink-0 items-center justify-center overflow-hidden ${
        this.shape() === 'circle' ? 'rounded-full' : 'rounded-lg'
      } ${this.TONE_CLASSES[this.tone()]}`,
  );
}
