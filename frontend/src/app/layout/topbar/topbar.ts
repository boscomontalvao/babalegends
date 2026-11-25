import { Component, inject, output } from '@angular/core';

import { CurrentUserStore } from '../../core/auth/current-user.store';
import { findRouteData, routeSignal } from '../../core/router/route-state';
import { CurrentGroup } from '../../features/groups/data-access/current-group';
import { Avatar } from '../../shared/avatar/avatar';
import { Icon } from '../../shared/icon/icon';

@Component({
  selector: 'app-topbar',
  imports: [Avatar, Icon],
  templateUrl: './topbar.html',
  host: {
    class:
      'sticky top-0 z-10 flex h-16 items-center justify-between bg-sidebar/90 px-4 backdrop-blur-xl sm:px-8',
  },
})
export class Topbar {
  protected readonly currentGroup = inject(CurrentGroup);
  protected readonly currentUserStore = inject(CurrentUserStore);
  protected readonly pageTitle = routeSignal((root) => findRouteData<string>(root, 'title'));

  public readonly menuToggle = output<void>();
}
