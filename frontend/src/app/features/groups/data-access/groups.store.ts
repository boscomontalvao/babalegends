import { computed, inject, Service } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';

import { SessionStore } from 'app/core/auth/session.store';
import { Group, GroupRole } from 'app/features/groups/data-access/group.model';
import { GroupsApi } from 'app/features/groups/data-access/groups.api';

/** The groups of the logged user (`GET /groups`), shared by every screen. Reloaded when the session changes. */
@Service()
export class GroupsStore {
  private readonly groupsApi = inject(GroupsApi);
  private readonly sessionStore = inject(SessionStore);

  private readonly groupsResource = rxResource({
    params: this.sessionStore.token,
    stream: () => this.groupsApi.listGroups(),
  });

  public readonly groups = computed(() =>
    this.groupsResource.hasValue() ? this.groupsResource.value() : [],
  );
  public readonly isLoaded = computed(() => this.groupsResource.hasValue());
  public readonly isLoading = computed(() => this.groupsResource.isLoading());
  public readonly error = computed(() => this.groupsResource.error());

  public reloadGroups(): void {
    this.groupsResource.reload();
  }

  public addGroup(group: Group): void {
    this.groupsResource.value.update((groups) => [...(groups ?? []), group]);
  }

  public updateGroup(updatedGroup: Group): void {
    this.groupsResource.value.update((groups) =>
      (groups ?? []).map((group) => (group.id === updatedGroup.id ? updatedGroup : group)),
    );
  }

  public removeGroup(groupId: string): void {
    this.groupsResource.value.update((groups) =>
      (groups ?? []).filter((group) => group.id !== groupId),
    );
  }

  public updateGroupRole(groupId: string, myRole: GroupRole): void {
    this.groupsResource.value.update((groups) =>
      (groups ?? []).map((group) => (group.id === groupId ? { ...group, myRole } : group)),
    );
  }
}
