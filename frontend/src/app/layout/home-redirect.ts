import { Component, computed, effect, inject } from '@angular/core';
import { Router } from '@angular/router';

import { GroupsStore } from 'app/features/groups/data-access/groups.store';
import { Shell } from 'app/layout/shell/shell';
import { Icon } from 'app/shared/icon/icon';

/**
 * Landing route (`/`) inside the authenticated shell: sends the user to their first group, or
 * shows an empty state with an action to open the create-group modal when they belong to none.
 */
@Component({
  selector: 'app-home-redirect',
  imports: [Icon],
  templateUrl: './home-redirect.html',
})
export class HomeRedirect {
  private readonly router = inject(Router);
  private readonly shell = inject(Shell, { optional: true });
  private readonly groupsStore = inject(GroupsStore);

  protected readonly hasNoGroups = computed(
    () => this.groupsStore.isLoaded() && this.groupsStore.groups().length === 0,
  );

  public constructor() {
    effect(() => {
      if (!this.groupsStore.isLoaded()) {
        return;
      }
      const firstGroup = this.groupsStore.groups().at(0);
      if (firstGroup) {
        void this.router.navigate(['/groups', firstGroup.id], { replaceUrl: true });
      }
    });
  }

  protected openCreateGroupDialog(): void {
    this.shell?.openCreateGroupDialog();
  }
}
