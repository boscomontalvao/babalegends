import { computed, inject } from '@angular/core';
import { toObservable } from '@angular/core/rxjs-interop';
import { CanActivateFn, Router } from '@angular/router';

import { GroupsStore } from 'app/features/groups/data-access/groups.store';
import { filter, map, take } from 'rxjs';

export const groupAdminGuard: CanActivateFn = (route) => {
  const groupsStore = inject(GroupsStore);
  const router = inject(Router);
  const groupId = route.paramMap.get('groupId');

  const settledState = computed(() => {
    if (groupsStore.isLoading()) {
      return null;
    }

    return {
      hasError: Boolean(groupsStore.error()),
      group: groupsStore.groups().find((item) => item.id === groupId)
    };
  });

  return toObservable(settledState).pipe(
    filter((state) => state !== null),
    take(1),
    map(({ hasError, group}) => {
      if (hasError || !group) {
        return true;
      }
      
      return group.myRole === 'ADMIN'
        ? true 
        : router.createUrlTree(['/groups', groupId]);
    })
  );
}