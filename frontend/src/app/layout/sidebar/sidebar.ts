import { Component, ElementRef, inject, output, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

import { CurrentUserStore } from '../../core/auth/current-user.store';
import { SessionStore } from '../../core/auth/session.store';
import { CurrentGroup } from '../../features/groups/data-access/current-group';
import { GroupsStore } from '../../features/groups/data-access/groups.store';
import { Avatar } from '../../shared/avatar/avatar';
import { Icon } from '../../shared/icon/icon';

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

  protected readonly currentUserStore = inject(CurrentUserStore);
  protected readonly groupsStore = inject(GroupsStore);
  protected readonly currentGroup = inject(CurrentGroup);
  protected readonly isGroupsMenuOpen = signal(false);

  /** Emitted when a navigation action happens so the mobile drawer can close itself. */
  public readonly navigated = output<void>();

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
