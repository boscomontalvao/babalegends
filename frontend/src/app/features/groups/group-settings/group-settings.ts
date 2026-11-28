import { Component, computed, DestroyRef, inject, linkedSignal, signal } from '@angular/core';
import { disabled, form, FormField, maxLength, submit, validate } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';

import { ApiError, toApiError } from 'app/core/http/api-error';
import { Icon } from 'app/shared/icon/icon';
import { CurrentGroup } from 'app/features/groups/data-access/current-group';
import { UpdateGroupRequest } from 'app/features/groups/data-access/group.model';
import { GroupsApi } from 'app/features/groups/data-access/groups.api';
import { GroupsStore } from 'app/features/groups/data-access/groups.store';

interface SettingsToast {
  tone: 'success' | 'error';
  message: string;
}

@Component({
  selector: 'app-group-settings',
  imports: [FormField, Icon],
  templateUrl: './group-settings.html',
})
export class GroupSettings {
  protected readonly GROUP_NAME_MAX_LENGTH = 150;
  private readonly TOAST_DURATION_MS = 5_000;

  private readonly currentGroup = inject(CurrentGroup);
  private readonly groupsApi = inject(GroupsApi);
  private readonly groupsStore = inject(GroupsStore);
  private readonly destroyRef = inject(DestroyRef);

  private toastTimerId: ReturnType<typeof setTimeout> | null = null;

  protected readonly group = this.currentGroup.group;
  protected readonly isAdmin = this.currentGroup.isAdmin;

  protected readonly settingsFormModel = linkedSignal(() => {
    const activeGroup = this.group();
    return {
      name: activeGroup?.name ?? '',
      allowMemberScheduling: activeGroup?.allowMemberScheduling ?? false,
    };
  });

  private readonly serverNameError = linkedSignal({
    source: this.settingsFormModel,
    computation: () => '',
  });

  protected readonly settingsForm = form(this.settingsFormModel, (path) => {
    disabled(path, () => !this.isAdmin());

    validate(path.name, ({ value }) =>
      value().trim().length === 0
        ? { kind: 'required', message: 'Informe o nome do grupo.' }
        : undefined,
    );
    maxLength(path.name, this.GROUP_NAME_MAX_LENGTH, {
      message: `O nome pode ter no máximo ${this.GROUP_NAME_MAX_LENGTH} caracteres.`,
    });
  });

  protected readonly toast = signal<SettingsToast | null>(null);

  protected readonly groupNameLength = computed(() => this.settingsForm.name().value().length);

  protected readonly nameErrorMessage = computed(() => {
    if (this.serverNameError()) {
      return this.serverNameError();
    }
    const nameField = this.settingsForm.name();
    const hasInteracted = nameField.touched() || nameField.dirty();
    return hasInteracted && nameField.invalid()
      ? (nameField.errors().at(0)?.message ?? '')
      : '';
  });

  private readonly hasRawInputDifference = computed(() => {
    const activeGroup = this.group();
    if (!activeGroup) {
      return false;
    }
    const { name, allowMemberScheduling } = this.settingsFormModel();
    return (
      name !== activeGroup.name || allowMemberScheduling !== activeGroup.allowMemberScheduling
    );
  });

  private readonly hasPayloadChanges = computed(() => {
    const payload = this.buildUpdatePayload();
    return payload.name !== undefined || payload.allowMemberScheduling !== undefined;
  });

  protected readonly canDiscard = computed(
    () => this.isAdmin() && this.hasRawInputDifference() && !this.settingsForm().submitting(),
  );

  protected readonly canSave = computed(
    () =>
      this.isAdmin() &&
      this.hasPayloadChanges() &&
      this.settingsForm().valid() &&
      !this.settingsForm().submitting(),
  );

  public constructor() {
    this.destroyRef.onDestroy(() => {
      if (this.toastTimerId !== null) {
        clearTimeout(this.toastTimerId);
      }
    });
  }

  protected discardChanges(): void {
    const activeGroup = this.group();
    if (!activeGroup || this.settingsForm().submitting()) {
      return;
    }
    this.settingsForm().reset();
    this.settingsFormModel.set({
      name: activeGroup.name,
      allowMemberScheduling: activeGroup.allowMemberScheduling,
    });
    this.dismissToast();
  }

  protected async saveSettings(event: Event): Promise<void> {
    event.preventDefault();
    if (!this.isAdmin()) {
      return;
    }
    await submit(this.settingsForm, async () => {
      const activeGroup = this.group();
      if (!activeGroup) {
        return;
      }
      const payload = this.buildUpdatePayload();
      if (payload.name === undefined && payload.allowMemberScheduling === undefined) {
        return;
      }

      this.dismissToast();
      try {
        const updatedGroup = await firstValueFrom(
          this.groupsApi.updateGroup(activeGroup.id, payload),
        );
        this.settingsForm().reset();
        this.groupsStore.updateGroup(updatedGroup);
        this.settingsFormModel.set({
          name: updatedGroup.name,
          allowMemberScheduling: updatedGroup.allowMemberScheduling,
        });
        this.showToast('success', 'Alterações salvas com sucesso.');
      } catch (error) {
        this.handleSaveError(toApiError(error));
      }
    });
  }

  protected dismissToast(): void {
    if (this.toastTimerId !== null) {
      clearTimeout(this.toastTimerId);
      this.toastTimerId = null;
    }
    this.toast.set(null);
  }

  private buildUpdatePayload(): UpdateGroupRequest {
    const activeGroup = this.group();
    if (!activeGroup) {
      return {};
    }
    const { name, allowMemberScheduling } = this.settingsFormModel();
    const trimmedName = name.trim();

    const payload: UpdateGroupRequest = {};
    if (trimmedName !== activeGroup.name) {
      payload.name = trimmedName;
    }
    if (allowMemberScheduling !== activeGroup.allowMemberScheduling) {
      payload.allowMemberScheduling = allowMemberScheduling;
    }
    return payload;
  }

  private handleSaveError(apiError: ApiError): void {
    if (apiError.status === 400 && apiError.fieldErrors['name']) {
      this.serverNameError.set(apiError.fieldErrors['name']);
      return;
    }
    if (apiError.status === 403) {
      this.groupsStore.reloadGroups();
      this.showToast('error', apiError.message);
      return;
    }
    if (apiError.status === 404) {
      this.groupsStore.reloadGroups();
      return;
    }
    this.showToast('error', apiError.message);
  }

  private showToast(tone: 'success' | 'error', message: string): void {
    if (this.toastTimerId !== null) {
      clearTimeout(this.toastTimerId);
    }
    this.toast.set({ tone, message });
    this.toastTimerId = setTimeout(() => {
      this.toast.set(null);
      this.toastTimerId = null;
    }, this.TOAST_DURATION_MS);
  }
}
