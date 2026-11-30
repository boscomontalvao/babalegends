import { Component, inject, signal, viewChild } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';

import { CreateGroupDialog } from 'app/features/groups/components/create-group-dialog';
import { CurrentGroup } from 'app/features/groups/data-access/current-group';
import { Group } from 'app/features/groups/data-access/group.model';
import { GroupsStore } from 'app/features/groups/data-access/groups.store';
import { NotFound } from 'app/shared/not-found/not-found';
import { Sidebar } from 'app/layout/sidebar/sidebar';
import { Topbar } from 'app/layout/topbar/topbar';

/** Layout of the authenticated area: sidebar, topbar and the active screen. */
@Component({
  selector: 'app-shell',
  imports: [CreateGroupDialog, NotFound, RouterOutlet, Sidebar, Topbar],
  templateUrl: './shell.html',
  host: {
    class: 'block min-h-dvh bg-bg text-text',
    '(document:keydown.escape)': 'closeDrawer()',
  },
})
export class Shell {
  private readonly router = inject(Router);
  private readonly createGroupDialog = viewChild.required(CreateGroupDialog);

  protected readonly groupsStore = inject(GroupsStore);
  protected readonly currentGroup = inject(CurrentGroup);
  protected readonly isDrawerOpen = signal(false);

  public openCreateGroupDialog(): void {
    this.closeDrawer();
    this.createGroupDialog().openDialog();
  }

  protected openDrawer(): void {
    this.isDrawerOpen.set(true);
  }

  protected closeDrawer(): void {
    this.isDrawerOpen.set(false);
  }

  protected handleGroupCreated(createdGroup: Group): void {
    this.groupsStore.addGroup(createdGroup);
    void this.router.navigate(['/groups', createdGroup.id]);
  }
}
