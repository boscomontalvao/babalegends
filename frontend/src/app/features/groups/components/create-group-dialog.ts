import {
  Component,
  computed,
  ElementRef,
  inject,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { form, FormField, maxLength, submit, validate } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';

import { toApiError } from 'app/core/http/api-error';
import { Group } from 'app/features/groups/data-access/group.model';
import { GroupsApi } from 'app/features/groups/data-access/groups.api';
import { Icon } from 'app/shared/icon/icon';

@Component({
  selector: 'app-create-group-dialog',
  imports: [FormField, Icon],
  templateUrl: './create-group-dialog.html',
})
export class CreateGroupDialog {
  protected readonly GROUP_NAME_MAX_LENGTH = 150;

  public readonly groupCreated = output<Group>();

  private readonly groupsApi = inject(GroupsApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');
  private readonly nameInputElement = viewChild.required<ElementRef<HTMLInputElement>>('nameInput');

  protected readonly groupFormModel = signal({ name: '', allowMemberScheduling: false });

  protected readonly groupForm = form(this.groupFormModel, (path) => {
    validate(path.name, ({ value }) =>
      value().trim().length === 0
        ? { kind: 'required', message: 'Informe o nome do grupo.' }
        : undefined,
    );
    maxLength(path.name, this.GROUP_NAME_MAX_LENGTH, {
      message: `O nome pode ter no máximo ${this.GROUP_NAME_MAX_LENGTH} caracteres.`,
    });
  });

  protected readonly serverNameError = signal('');
  protected readonly generalErrorMessage = signal('');

  protected readonly groupNameLength = computed(() => this.groupForm.name().value().length);

  protected readonly nameErrorMessage = computed(() => {
    const serverError = this.serverNameError();
    if (serverError) {
      return serverError;
    }
    const nameField = this.groupForm.name();
    const hasInteracted = nameField.touched() || nameField.dirty();
    return hasInteracted && nameField.invalid()
      ? (nameField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly canCreateGroup = computed(
    () =>
      this.groupForm().valid() &&
      !this.groupForm().submitting() &&
      this.serverNameError() === '',
  );

  public openDialog(): void {
    this.groupFormModel.set({ name: '', allowMemberScheduling: false });
    this.groupForm().reset();
    this.serverNameError.set('');
    this.generalErrorMessage.set('');

    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.showModal === 'function') {
      dialog.showModal();
    } else {
      dialog.setAttribute('open', '');
    }
    this.nameInputElement().nativeElement.focus();
  }

  protected closeDialog(): void {
    if (this.groupForm().submitting()) {
      return;
    }
    this.hideDialogElement();
  }

  protected handleDialogCancel(event: Event): void {
    if (this.groupForm().submitting()) {
      event.preventDefault();
    }
  }

  protected clearErrors(): void {
    if (this.serverNameError()) {
      this.serverNameError.set('');
    }
    if (this.generalErrorMessage()) {
      this.generalErrorMessage.set('');
    }
  }

  protected async submitCreateGroup(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.groupForm, async () => {
      this.serverNameError.set('');
      this.generalErrorMessage.set('');

      try {
        const { name, allowMemberScheduling } = this.groupFormModel();
        const createdGroup = await firstValueFrom(
          this.groupsApi.createGroup({ name: name.trim(), allowMemberScheduling }),
        );
        this.hideDialogElement();
        this.groupCreated.emit(createdGroup);
      } catch (error) {
        const apiError = toApiError(error);
        if (apiError.status === 400 && apiError.fieldErrors['name']) {
          this.serverNameError.set(apiError.fieldErrors['name']);
        } else {
          this.generalErrorMessage.set(apiError.message);
        }
      }
    });
  }

  private hideDialogElement(): void {
    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.close === 'function') {
      dialog.close();
    } else {
      dialog.removeAttribute('open');
    }
  }
}
