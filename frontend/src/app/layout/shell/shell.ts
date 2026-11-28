import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { CurrentGroup } from 'app/features/groups/data-access/current-group';
import { GroupsStore } from 'app/features/groups/data-access/groups.store';
import { NotFound } from 'app/shared/not-found/not-found';
import { Sidebar } from 'app/layout/sidebar/sidebar';
import { Topbar } from 'app/layout/topbar/topbar';

/** Layout of the authenticated area: sidebar, topbar and the active screen. */
@Component({
  selector: 'app-shell',
  imports: [NotFound, RouterOutlet, Sidebar, Topbar],
  templateUrl: './shell.html',
  host: {
    class: 'block min-h-dvh bg-bg text-text',
    '(document:keydown.escape)': 'closeDrawer()',
  },
})
export class Shell {
  protected readonly groupsStore = inject(GroupsStore);
  protected readonly currentGroup = inject(CurrentGroup);
  protected readonly isDrawerOpen = signal(false);

  protected openDrawer(): void {
    this.isDrawerOpen.set(true);
  }

  protected closeDrawer(): void {
    this.isDrawerOpen.set(false);
  }
}
