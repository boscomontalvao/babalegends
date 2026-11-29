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
  selector: 'app-delete-account-dialog',
  imports: [FormField, Icon],
  templateUrl: './delete-account-dialog.html',
})
export class DeleteAccountDialog {
  private readonly SOLE_ADMIN_PREFIX = 'You are the only admin of: ';
  private readonly SOLE_ADMIN_SUFFIX_PATTERN =
    /\. Promote another admin in each of them before deleting your account\.?$/;

  public readonly accountDeleted = output<void>();

  private readonly profileApi = inject(ProfileApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  protected readonly deleteFormModel = signal({ password: '' });
  protected readonly deleteForm = form(this.deleteFormModel, (path) => {
    validate(path.password, ({ value }) =>
      value().trim().length === 0 ? { kind: 'required' } : undefined,
    );
  });

  protected readonly isPasswordVisible = signal(false);
  protected readonly serverPasswordError = signal('');
  protected readonly soleAdminGroupNames = signal('');
  protected readonly generalErrorMessage = signal('');

  protected readonly canDeleteAccount = computed(
    () =>
      !this.deleteForm().invalid() &&
      !this.deleteForm().submitting() &&
      this.serverPasswordError() === '',
  );

  public openDialog(): void {
    this.deleteFormModel.set({ password: '' });
    this.deleteForm().reset();
    this.isPasswordVisible.set(false);
    this.serverPasswordError.set('');
    this.soleAdminGroupNames.set('');
    this.generalErrorMessage.set('');

    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.showModal === 'function') {
      dialog.showModal();
    } else {
      dialog.setAttribute('open', '');
    }
  }

  protected closeDialog(): void {
    if (this.deleteForm().submitting()) {
      return;
    }
    this.hideDialogElement();
  }

  protected handleDialogCancel(event: Event): void {
    if (this.deleteForm().submitting()) {
      event.preventDefault();
    }
  }

  protected togglePasswordVisibility(): void {
    this.isPasswordVisible.update((visible) => !visible);
  }

  protected clearPasswordError(): void {
    if (this.serverPasswordError()) {
      this.serverPasswordError.set('');
    }
    if (this.generalErrorMessage()) {
      this.generalErrorMessage.set('');
    }
  }

  protected async submitDeleteAccount(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.deleteForm, async () => {
      this.serverPasswordError.set('');
      this.soleAdminGroupNames.set('');
      this.generalErrorMessage.set('');

      try {
        const { password } = this.deleteFormModel();
        await firstValueFrom(this.profileApi.deleteMyAccount({ password }));
        this.hideDialogElement();
        this.accountDeleted.emit();
      } catch (error) {
        const apiError = toApiError(error);
        if (apiError.status === 400) {
          if (apiError.fieldErrors['password'] || /password/i.test(apiError.message)) {
            this.serverPasswordError.set('Senha atual incorreta.');
          } else {
            this.generalErrorMessage.set(apiError.message);
          }
        } else if (apiError.status === 409) {
          if (
            apiError.message.startsWith(this.SOLE_ADMIN_PREFIX) &&
            this.SOLE_ADMIN_SUFFIX_PATTERN.test(apiError.message)
          ) {
            const groupNames = apiError.message
              .slice(this.SOLE_ADMIN_PREFIX.length)
              .replace(this.SOLE_ADMIN_SUFFIX_PATTERN, '');
            this.soleAdminGroupNames.set(groupNames);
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
