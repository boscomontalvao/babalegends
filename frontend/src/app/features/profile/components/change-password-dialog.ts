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

import { toApiError } from 'app/core/http/api-error';
import { ProfileApi } from 'app/features/profile/data-access/profile.api';
import { Icon } from 'app/shared/icon/icon';

@Component({
  selector: 'app-change-password-dialog',
  imports: [FormField, Icon],
  templateUrl: './change-password-dialog.html',
})
export class ChangePasswordDialog {
  private readonly PASSWORD_MIN_LENGTH = 8;
  private readonly PASSWORD_MAX_LENGTH = 72;

  public readonly passwordUpdated = output<void>();

  private readonly profileApi = inject(ProfileApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  protected readonly passwordFormModel = signal({
    currentPassword: '',
    newPassword: '',
    confirmPassword: '',
  });

  protected readonly passwordForm = form(this.passwordFormModel, (path) => {
    validate(path.currentPassword, ({ value }) =>
      value().trim().length === 0 ? { kind: 'required' } : undefined,
    );

    validate(path.newPassword, ({ value }) => {
      const currentValue = value();
      if (currentValue.trim().length === 0 || currentValue.length < this.PASSWORD_MIN_LENGTH) {
        return {
          kind: 'minLength',
          message: 'A nova senha precisa ter pelo menos 8 caracteres.',
        };
      }
      if (currentValue.length > this.PASSWORD_MAX_LENGTH) {
        return {
          kind: 'maxLength',
          message: `A nova senha pode ter no máximo ${this.PASSWORD_MAX_LENGTH} caracteres.`,
        };
      }
      return undefined;
    });

    validate(path.confirmPassword, ({ value, valueOf }) => {
      if (value() !== valueOf(path.newPassword)) {
        return { kind: 'mismatch', message: 'As senhas não conferem.' };
      }
      return value().length === 0 ? { kind: 'required' } : undefined;
    });
  });

  protected readonly isCurrentPasswordVisible = signal(false);
  protected readonly isNewPasswordVisible = signal(false);
  protected readonly isConfirmPasswordVisible = signal(false);
  protected readonly serverCurrentPasswordError = signal('');
  protected readonly serverNewPasswordError = signal('');
  protected readonly generalErrorMessage = signal('');

  protected readonly currentPasswordErrorMessage = computed(() =>
    this.serverCurrentPasswordError(),
  );

  protected readonly newPasswordErrorMessage = computed(() => {
    const serverError = this.serverNewPasswordError();
    if (serverError) {
      return serverError;
    }
    const newPasswordField = this.passwordForm.newPassword();
    if (newPasswordField.touched() && newPasswordField.invalid()) {
      return newPasswordField.errors().at(0)?.message ?? '';
    }
    return '';
  });

  protected readonly confirmPasswordErrorMessage = computed(() => {
    const confirmField = this.passwordForm.confirmPassword();
    if (confirmField.touched() && confirmField.invalid()) {
      return confirmField.errors().at(0)?.message ?? '';
    }
    return '';
  });

  protected readonly canSavePassword = computed(
    () =>
      !this.passwordForm().invalid() &&
      !this.passwordForm().submitting() &&
      this.serverCurrentPasswordError() === '' &&
      this.serverNewPasswordError() === '',
  );

  public openDialog(): void {
    this.passwordFormModel.set({
      currentPassword: '',
      newPassword: '',
      confirmPassword: '',
    });
    this.passwordForm().reset();
    this.isCurrentPasswordVisible.set(false);
    this.isNewPasswordVisible.set(false);
    this.isConfirmPasswordVisible.set(false);
    this.serverCurrentPasswordError.set('');
    this.serverNewPasswordError.set('');
    this.generalErrorMessage.set('');

    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.showModal === 'function') {
      dialog.showModal();
    } else {
      dialog.setAttribute('open', '');
    }
  }

  protected closeDialog(): void {
    if (this.passwordForm().submitting()) {
      return;
    }
    this.hideDialogElement();
  }

  protected handleDialogCancel(event: Event): void {
    if (this.passwordForm().submitting()) {
      event.preventDefault();
    }
  }

  protected toggleCurrentPasswordVisibility(): void {
    this.isCurrentPasswordVisible.update((visible) => !visible);
  }

  protected toggleNewPasswordVisibility(): void {
    this.isNewPasswordVisible.update((visible) => !visible);
  }

  protected toggleConfirmPasswordVisibility(): void {
    this.isConfirmPasswordVisible.update((visible) => !visible);
  }

  protected clearCurrentPasswordErrors(): void {
    if (this.serverCurrentPasswordError()) {
      this.serverCurrentPasswordError.set('');
    }
    if (this.generalErrorMessage()) {
      this.generalErrorMessage.set('');
    }
  }

  protected clearNewPasswordErrors(): void {
    if (this.serverNewPasswordError()) {
      this.serverNewPasswordError.set('');
    }
    if (this.generalErrorMessage()) {
      this.generalErrorMessage.set('');
    }
  }

  protected async submitChangePassword(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.passwordForm, async () => {
      this.serverCurrentPasswordError.set('');
      this.serverNewPasswordError.set('');
      this.generalErrorMessage.set('');

      try {
        const { currentPassword, newPassword } = this.passwordFormModel();
        await firstValueFrom(
          this.profileApi.updateUserPassword({
            currentPassword,
            newPassword,
          }),
        );
        this.hideDialogElement();
        this.passwordUpdated.emit();
      } catch (error) {
        const apiError = toApiError(error);
        if (apiError.status === 400) {
          if (apiError.fieldErrors['newPassword']) {
            this.serverNewPasswordError.set(
              'A nova senha precisa ter pelo menos 8 caracteres.',
            );
          } else if (
            apiError.fieldErrors['currentPassword'] ||
            /current password|incorrect/i.test(apiError.message)
          ) {
            this.serverCurrentPasswordError.set('Senha atual incorreta.');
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
