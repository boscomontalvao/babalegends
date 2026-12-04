import { computed, inject, Service } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';

import { CurrentUserStore } from 'app/core/auth/current-user.store';
import { routeSignal, findRouteParam } from 'app/core/router/route-state';
import { GROUP_ROLE_LABELS, Member } from 'app/features/groups/data-access/group.model';
import { GroupsApi } from 'app/features/groups/data-access/groups.api';
import { GroupsStore } from 'app/features/groups/data-access/groups.store';

/**
 * The group the user is looking at. It is derived from the `:groupId` of the URL and never set by hand:
 * to change group, navigate. Only groups the user belongs to are accepted, so an id that is not in the
 * list is "not found" and nothing says whether it exists.
 */
@Service()
export class CurrentGroup {
  private readonly currentUserStore = inject(CurrentUserStore);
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
  public readonly members = computed(() => {
    const members = this.groupMembersResource.hasValue() ? this.groupMembersResource.value() : [];
    const currentUser = this.currentUserStore.user();
    if (!currentUser) {
      return members;
    }
    return members.map((member) =>
      member.userId === currentUser.id
        ? { ...member, name: currentUser.name, picture: currentUser.picture }
        : member,
    );
  });
  public readonly isMembersLoading = computed(
    () => !this.groupMembersResource.hasValue() && this.groupMembersResource.isLoading(),
  );
  public readonly membersError = computed(() => this.groupMembersResource.error());

  public readonly memberCount = computed(() =>
    this.groupMembersResource.hasValue() ? this.groupMembersResource.value().length : undefined,
  );

  public reloadGroupMembers(): void {
    this.groupMembersResource.reload();
  }

  public upsertGroupMember(updatedMember: Member): void {
    this.groupMembersResource.value.update((members) => {
      const currentMembers = members ?? [];
      const exists = currentMembers.some((member) => member.userId === updatedMember.userId);
      return exists
        ? currentMembers.map((member) =>
            member.userId === updatedMember.userId ? updatedMember : member,
          )
        : [...currentMembers, updatedMember];
    });
  }

  public updateGroupMemberCardSummary(userId: string, overall: number, calibrated: boolean): void {
    this.groupMembersResource.value.update((members) =>
      (members ?? []).map((member) =>
        member.userId === userId ? { ...member, overall, calibrated } : member,
      ),
    );
  }

  public removeGroupMemberLocally(userId: string): void {
    this.groupMembersResource.value.update((members) =>
      (members ?? []).filter((member) => member.userId !== userId),
    );
  }
}
