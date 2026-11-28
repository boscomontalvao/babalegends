import { Component, computed, inject, input, signal } from '@angular/core';
import { FormField, form, maxLength, required, submit } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { toApiError } from 'app/core/http/api-error';
import { GroupsApi } from 'app/features/groups/data-access/groups.api';
import { GroupsStore } from 'app/features/groups/data-access/groups.store';

@Component({
  selector: 'app-create-group',
  imports: [FormField, RouterLink],
  templateUrl: './create-group.html',
})
export class CreateGroup {
  private readonly GROUP_NAME_MAX_LENGTH = 150;

  private readonly groupsApi = inject(GroupsApi);
  private readonly groupsStore = inject(GroupsStore);
  private readonly router = inject(Router);

  public readonly returnGroupId = input<string>();

  protected readonly hasGroups = computed(() => this.groupsStore.groups().length > 0);
  protected readonly cancelRouteCommands = computed(() => {
    const targetGroupId = this.returnGroupId();
    const hasTargetGroup =
      targetGroupId !== undefined &&
      this.groupsStore.groups().some((group) => group.id === targetGroupId);
    return hasTargetGroup ? ['/groups', targetGroupId] : ['/'];
  });
  protected readonly groupFormModel = signal({ name: '', allowMemberScheduling: false });
  protected readonly groupForm = form(this.groupFormModel, (path) => {
    required(path.name, { message: 'Informe o nome do grupo.' });
    maxLength(path.name, this.GROUP_NAME_MAX_LENGTH, {
      message: `O nome pode ter no máximo ${this.GROUP_NAME_MAX_LENGTH} caracteres.`,
    });
  });
  protected readonly errorMessage = signal('');

  protected async submitCreateGroup(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.groupForm, async () => {
      this.errorMessage.set('');
      try {
        const { name, allowMemberScheduling } = this.groupFormModel();
        const createdGroup = await firstValueFrom(
          this.groupsApi.createGroup({ name: name.trim(), allowMemberScheduling }),
        );
        this.groupsStore.addGroup(createdGroup);
        await this.router.navigate(['/groups', createdGroup.id]);
      } catch (error) {
        this.errorMessage.set(toApiError(error).message);
      }
    });
  }
}
