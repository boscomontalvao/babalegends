import { Component, ElementRef, inject, output, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

import { CurrentUserStore } from 'app/core/auth/current-user.store';
import { SessionStore } from 'app/core/auth/session.store';
import { findRouteParam, routeSignal } from 'app/core/router/route-state';
import { CurrentGroup } from 'app/features/groups/data-access/current-group';
import { GroupsStore } from 'app/features/groups/data-access/groups.store';
import { Avatar } from 'app/shared/avatar/avatar';
import { Icon } from 'app/shared/icon/icon';

@Component({
  selector: 'app-sidebar',
  imports: [Avatar, Icon, RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html',
  host: {
    class: 'flex h-full w-60 shrink-0 flex-col justify-between bg-sidebar',
    '(document:click)': 'handleDocumentClick($event)',
    '(document:keydown.escape)': 'closeGroupsMenu()',
  },
})
export class Sidebar {
  private readonly hostElement = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly sessionStore = inject(SessionStore);
  private readonly activeGroupSection = routeSignal((root) => {
    const activeGroupId = findRouteParam(root, 'groupId');
    if (!activeGroupId) {
      return undefined;
    }

    const urlSegments: string[] = [];
    for (let route = root.firstChild; route; route = route.firstChild) {
      for (const segment of route.url) {
        urlSegments.push(segment.path);
      }
    }

    if (urlSegments[0] === 'groups' && urlSegments[1] === activeGroupId) {
      return urlSegments[2];
    }
    return undefined;
  });

  protected readonly currentUserStore = inject(CurrentUserStore);
  protected readonly groupsStore = inject(GroupsStore);
  protected readonly currentGroup = inject(CurrentGroup);
  protected readonly isGroupsMenuOpen = signal(false);

  /** Emitted when a navigation action happens so the mobile drawer can close itself. */
  public readonly navigated = output<void>();
  /** Emitted when the user requests to open the create-group modal. */
  public readonly createGroupRequested = output<void>();

  protected buildGroupRouteCommands(groupId: string): string[] {
    const section = this.activeGroupSection();
    return section ? ['/groups', groupId, section] : ['/groups', groupId];
  }

  protected toggleGroupsMenu(): void {
    this.isGroupsMenuOpen.update((isOpen) => !isOpen);
  }

  protected closeGroupsMenu(): void {
    this.isGroupsMenuOpen.set(false);
  }

  protected handleNavigation(): void {
    this.isGroupsMenuOpen.set(false);
    this.navigated.emit();
  }

  protected requestCreateGroup(): void {
    this.isGroupsMenuOpen.set(false);
    this.createGroupRequested.emit();
  }

  protected signOut(): void {
    this.sessionStore.signOut();
  }

  protected handleDocumentClick(event: Event): void {
    const clickedTarget = event.target;
    if (
      this.isGroupsMenuOpen() &&
      clickedTarget instanceof Node &&
      !this.hostElement.nativeElement.contains(clickedTarget)
    ) {
      this.isGroupsMenuOpen.set(false);
    }
  }
}
