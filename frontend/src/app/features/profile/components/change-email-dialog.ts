import {
  Component,
  computed,
  ElementRef,
  inject,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { form, FormField, submit, validate } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';

import { User } from 'app/core/auth/user.model';
import { toApiError } from 'app/core/http/api-error';
import { ProfileApi } from 'app/features/profile/data-access/profile.api';
import { Icon } from 'app/shared/icon/icon';

@Component({
  selector: 'app-change-email-dialog',
  imports: [FormField, Icon],
  templateUrl: './change-email-dialog.html',
})
export class ChangeEmailDialog {
  private readonly EMAIL_MAX_LENGTH = 150;
  private readonly EMAIL_PATTERN = /^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\.)+[A-Za-z]{2,}$/;

  public readonly emailUpdated = output<User>();

  private readonly profileApi = inject(ProfileApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  protected readonly emailFormModel = signal({ newEmail: '', currentPassword: '' });
  protected readonly emailForm = form(this.emailFormModel, (path) => {
    validate(path.newEmail, ({ value }) => {
      const trimmedEmail = value().trim();
      if (
        trimmedEmail.length === 0 ||
        trimmedEmail.length > this.EMAIL_MAX_LENGTH ||
        !this.EMAIL_PATTERN.test(trimmedEmail)
      ) {
        return { kind: 'email', message: 'Informe um e-mail válido.' };
      }
      return undefined;
    });

    validate(path.currentPassword, ({ value }) =>
      value().trim().length === 0 ? { kind: 'required' } : undefined,
    );
  });

  protected readonly isPasswordVisible = signal(false);
  protected readonly serverEmailError = signal('');
  protected readonly serverPasswordError = signal('');
  protected readonly generalErrorMessage = signal('');

  protected readonly newEmailErrorMessage = computed(() => {
    const serverError = this.serverEmailError();
    if (serverError) {
      return serverError;
    }
    const emailField = this.emailForm.newEmail();
    if (emailField.touched() && emailField.invalid()) {
      return emailField.errors().at(0)?.message ?? '';
    }
    return '';
  });

  protected readonly currentPasswordErrorMessage = computed(() => this.serverPasswordError());

  protected readonly canSaveEmail = computed(
    () =>
      !this.emailForm().invalid() &&
      !this.emailForm().submitting() &&
      this.serverEmailError() === '' &&
      this.serverPasswordError() === '',
  );

  public openDialog(): void {
    this.emailFormModel.set({ newEmail: '', currentPassword: '' });
    this.emailForm().reset();
    this.isPasswordVisible.set(false);
    this.serverEmailError.set('');
    this.serverPasswordError.set('');
    this.generalErrorMessage.set('');

    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.showModal === 'function') {
      dialog.showModal();
    } else {
      dialog.setAttribute('open', '');
    }
  }

  protected closeDialog(): void {
    if (this.emailForm().submitting()) {
      return;
    }
    this.hideDialogElement();
  }

  protected handleDialogCancel(event: Event): void {
    if (this.emailForm().submitting()) {
      event.preventDefault();
    }
  }

  protected togglePasswordVisibility(): void {
    this.isPasswordVisible.update((visible) => !visible);
  }

  protected clearNewEmailErrors(): void {
    if (this.serverEmailError()) {
      this.serverEmailError.set('');
    }
    if (this.generalErrorMessage()) {
      this.generalErrorMessage.set('');
    }
  }

  protected clearCurrentPasswordErrors(): void {
    if (this.serverPasswordError()) {
      this.serverPasswordError.set('');
    }
    if (this.generalErrorMessage()) {
      this.generalErrorMessage.set('');
    }
  }

  protected async submitChangeEmail(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.emailForm, async () => {
      this.serverEmailError.set('');
      this.serverPasswordError.set('');
      this.generalErrorMessage.set('');

      try {
        const { newEmail, currentPassword } = this.emailFormModel();
        const updatedUser = await firstValueFrom(
          this.profileApi.updateUserProfile({
            newEmail: newEmail.trim(),
            currentPassword,
          }),
        );
        this.hideDialogElement();
        this.emailUpdated.emit(updatedUser);
      } catch (error) {
        const apiError = toApiError(error);
        if (apiError.status === 409) {
          this.serverEmailError.set('Este e-mail já está em uso.');
        } else if (apiError.status === 400) {
          if (apiError.fieldErrors['newEmail']) {
            this.serverEmailError.set('Informe um e-mail válido.');
          } else if (
            apiError.fieldErrors['currentPassword'] ||
            /password/i.test(apiError.message)
          ) {
            this.serverPasswordError.set('Senha atual incorreta.');
          } else {
            this.generalErrorMessage.set(apiError.message);
          }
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
