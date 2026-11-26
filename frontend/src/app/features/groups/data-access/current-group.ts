import { computed, inject, Service } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';

import { routeSignal, findRouteParam } from '../../../core/router/route-state';
import { GROUP_ROLE_LABELS } from './group.model';
import { GroupsApi } from './groups.api';
import { GroupsStore } from './groups.store';

/**
 * The group the user is looking at. It is derived from the `:groupId` of the URL and never set by hand:
 * to change group, navigate. Only groups the user belongs to are accepted, so an id that is not in the
 * list is "not found" and nothing says whether it exists.
 */
@Service()
export class CurrentGroup {
  private readonly groupsStore = inject(GroupsStore);
  private readonly groupsApi = inject(GroupsApi);

  public readonly groupId = routeSignal((root) => findRouteParam(root, 'groupId'));

  public readonly group = computed(() => {
    const groupId = this.groupId();
    return groupId === undefined
      ? undefined
      : this.groupsStore.groups().find((group) => group.id === groupId);
  });
  public readonly notFound = computed(() =>
    this.groupId() !== undefined && this.groupsStore.isLoaded() && this.group() === undefined
  );

  public readonly myRole = computed(() => this.group()?.myRole);
  public readonly myRoleLabel = computed(() => {
    const role = this.myRole();
    return role ? GROUP_ROLE_LABELS[role] : undefined;
  });
  public readonly isAdmin = computed(() => this.myRole() === 'ADMIN');
  public readonly canScheduleMatches = computed(() =>
    this.isAdmin() || Boolean(this.group()?.allowMemberScheduling),
  );

  private readonly groupMembersResource = rxResource({
    params: () => this.group()?.id,
    stream: ({ params }) => this.groupsApi.listGroupMembers(params),
  });
  public readonly members = computed(() =>
    this.groupMembersResource.hasValue() ? this.groupMembersResource.value() : [],
  );

  public readonly memberCount = computed(() =>
    this.groupMembersResource.hasValue() ? this.groupMembersResource.value().length : undefined,
  );

  public reloadGroupMembers(): void {
    this.groupMembersResource.reload();
  }
}
