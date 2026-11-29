import { Component, computed, ElementRef, inject, output, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { CurrentUserStore } from 'app/core/auth/current-user.store';
import { SessionStore } from 'app/core/auth/session.store';
import { BreadcrumbLabelStore } from 'app/core/router/breadcrumb-label.store';
import { findRouteData, routeSignal } from 'app/core/router/route-state';
import { CurrentGroup } from 'app/features/groups/data-access/current-group';
import { Avatar } from 'app/shared/avatar/avatar';
import { Icon } from 'app/shared/icon/icon';

@Component({
  selector: 'app-topbar',
  imports: [Avatar, Icon, RouterLink],
  templateUrl: './topbar.html',
  host: {
    class:
      'sticky top-0 z-20 flex h-16 items-center justify-between bg-sidebar/90 px-4 backdrop-blur-xl sm:px-8',
    '(document:click)': 'handleDocumentClick($event)',
    '(document:keydown.escape)': 'closeProfileMenu()',
  },
})
export class Topbar {
  private readonly hostElement = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly sessionStore = inject(SessionStore);
  private readonly breadcrumbLabelStore = inject(BreadcrumbLabelStore);
  private readonly pageTitle = routeSignal((root) => findRouteData<string>(root, 'title'));

  protected readonly currentGroup = inject(CurrentGroup);
  protected readonly currentUserStore = inject(CurrentUserStore);
  protected readonly sectionTitle = routeSignal((root) => findRouteData<string>(root, 'section'));
  protected readonly sectionPath = routeSignal((root) => findRouteData<string>(root, 'sectionPath'));
  protected readonly leafTitle = computed(
    () => this.breadcrumbLabelStore.leafLabel() ?? this.pageTitle(),
  );
  protected readonly isProfileMenuOpen = signal(false);

  public readonly menuToggle = output<void>();

  protected toggleProfileMenu(): void {
    this.isProfileMenuOpen.update((isOpen) => !isOpen);
  }

  protected closeProfileMenu(): void {
    this.isProfileMenuOpen.set(false);
  }

  protected signOut(): void {
    this.isProfileMenuOpen.set(false);
    this.sessionStore.signOut();
  }

  protected handleDocumentClick(event: Event): void {
    const clickedTarget = event.target;
    if (
      this.isProfileMenuOpen() &&
      clickedTarget instanceof Node &&
      !this.hostElement.nativeElement.contains(clickedTarget)
    ) {
      this.isProfileMenuOpen.set(false);
    }
  }
}
