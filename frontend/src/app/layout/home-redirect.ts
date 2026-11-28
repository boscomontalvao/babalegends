import { Component, effect, inject } from '@angular/core';
import { Router } from '@angular/router';

import { GroupsStore } from 'app/features/groups/data-access/groups.store';

/**
 * Landing route (`/`) inside the authenticated shell: sends the user to their first group, or to
 * `/groups/new` when they do not belong to any group yet.
 */
@Component({
  selector: 'app-home-redirect',
  template: `
    <div role="status" aria-busy="true" class="py-12 text-sm text-text-muted">
      Carregando seus grupos…
    </div>
  `,
})
export class HomeRedirect {
  private readonly groupsStore = inject(GroupsStore);
  private readonly router = inject(Router);

  public constructor() {
    effect(() => {
      if (!this.groupsStore.isLoaded()) {
        return;
      }
      const firstGroup = this.groupsStore.groups().at(0);
      const targetRoute = firstGroup ? ['/groups', firstGroup.id] : ['/groups/new'];
      void this.router.navigate(targetRoute, { replaceUrl: true });
    });
  }
}
