import { Component, computed, inject, input, signal } from '@angular/core';
import { FormField, form, submit, validate } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { AuthApi } from 'app/core/auth/auth.api';
import { CurrentUserStore } from 'app/core/auth/current-user.store';
import { SessionStore } from 'app/core/auth/session.store';
import { toApiError } from 'app/core/http/api-error';
import { AuthShell } from 'app/features/auth/components/auth-shell';
import { resolveReturnUrl } from 'app/features/auth/utils/resolve-return-url';
import { Icon } from 'app/shared/icon/icon';

@Component({
  selector: 'app-register',
  imports: [AuthShell, FormField, Icon, RouterLink],
  templateUrl: './register.html',
})
export class Register {
  private readonly NAME_MAX_LENGTH = 150;
  private readonly EMAIL_MAX_LENGTH = 150;
  private readonly EMAIL_PATTERN = /^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\.)+[A-Za-z]{2,}$/;
  private readonly PASSWORD_MIN_LENGTH = 8;
  private readonly PASSWORD_MAX_LENGTH = 72;

  private readonly authApi = inject(AuthApi);
  private readonly currentUserStore = inject(CurrentUserStore);
  private readonly sessionStore = inject(SessionStore);
  private readonly router = inject(Router);

  /** Bound from the `returnUrl` query param. */
  public readonly returnUrl = input<string>();

  protected readonly registerFormModel = signal({
    name: '',
    email: '',
    password: '',
    confirmPassword: '',
  });

  protected readonly registerForm = form(this.registerFormModel, (path) => {
    validate(path.name, ({ value }) => {
      const trimmedName = value().trim();
      if (trimmedName.length === 0) {
        return { kind: 'required', message: 'Informe seu nome.' };
      }
      if (trimmedName.length > this.NAME_MAX_LENGTH) {
        return {
          kind: 'maxLength',
          message: `O nome pode ter no máximo ${this.NAME_MAX_LENGTH} caracteres.`,
        };
      }
      return undefined;
    });

    validate(path.email, ({ value }) => {
      const trimmedEmail = value().trim();
      if (trimmedEmail.length === 0) {
        return { kind: 'required', message: 'Informe o e-mail.' };
      }
      if (trimmedEmail.length > this.EMAIL_MAX_LENGTH) {
        return {
          kind: 'maxLength',
          message: `O e-mail pode ter no máximo ${this.EMAIL_MAX_LENGTH} caracteres.`,
        };
      }
      if (!this.EMAIL_PATTERN.test(trimmedEmail)) {
        return { kind: 'email', message: 'Informe um e-mail válido.' };
      }
      return undefined;
    });

    validate(path.password, ({ value }) => {
      const currentValue = value();
      if (currentValue.trim().length === 0 || currentValue.length < this.PASSWORD_MIN_LENGTH) {
        return {
          kind: 'minLength',
          message: 'A senha precisa ter pelo menos 8 caracteres.',
        };
      }
      if (currentValue.length > this.PASSWORD_MAX_LENGTH) {
        return {
          kind: 'maxLength',
          message: `A senha pode ter no máximo ${this.PASSWORD_MAX_LENGTH} caracteres.`,
        };
      }
      return undefined;
    });

    validate(path.confirmPassword, ({ value, valueOf }) => {
      const currentValue = value();
      if (currentValue.length === 0) {
        return { kind: 'required', message: 'Confirme sua senha.' };
      }
      if (currentValue !== valueOf(path.password)) {
        return { kind: 'mismatch', message: 'As senhas não conferem.' };
      }
      return undefined;
    });
  });

  protected readonly isPasswordVisible = signal(false);
  protected readonly isConfirmPasswordVisible = signal(false);
  protected readonly serverNameError = signal('');
  protected readonly serverEmailError = signal('');
  protected readonly serverPasswordError = signal('');
  protected readonly generalErrorMessage = signal('');

  protected readonly nameErrorMessage = computed(() => {
    const serverError = this.serverNameError();
    if (serverError) {
      return serverError;
    }
    const nameField = this.registerForm.name();
    return nameField.touched() && nameField.invalid()
      ? (nameField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly emailErrorMessage = computed(() => {
    const serverError = this.serverEmailError();
    if (serverError) {
      return serverError;
    }
    const emailField = this.registerForm.email();
    return emailField.touched() && emailField.invalid()
      ? (emailField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly passwordErrorMessage = computed(() => {
    const serverError = this.serverPasswordError();
    if (serverError) {
      return serverError;
    }
    const passwordField = this.registerForm.password();
    return passwordField.touched() && passwordField.invalid()
      ? (passwordField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly confirmPasswordErrorMessage = computed(() => {
    const confirmField = this.registerForm.confirmPassword();
    return confirmField.touched() && confirmField.invalid()
      ? (confirmField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly canSubmitRegister = computed(
    () =>
      !this.registerForm().invalid() &&
      !this.registerForm().submitting() &&
      this.serverNameError() === '' &&
      this.serverEmailError() === '' &&
      this.serverPasswordError() === '',
  );

  protected togglePasswordVisibility(): void {
    this.isPasswordVisible.update((visible) => !visible);
  }

  protected toggleConfirmPasswordVisibility(): void {
    this.isConfirmPasswordVisible.update((visible) => !visible);
  }

  protected clearNameErrors(): void {
    if (this.serverNameError()) {
      this.serverNameError.set('');
    }
    if (this.generalErrorMessage()) {
      this.generalErrorMessage.set('');
    }
  }

  protected clearEmailErrors(): void {
    if (this.serverEmailError()) {
      this.serverEmailError.set('');
    }
    if (this.generalErrorMessage()) {
      this.generalErrorMessage.set('');
    }
  }

  protected clearPasswordErrors(): void {
    if (this.serverPasswordError()) {
      this.serverPasswordError.set('');
    }
    if (this.generalErrorMessage()) {
      this.generalErrorMessage.set('');
    }
  }

  protected async submitRegister(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.registerForm, async () => {
      this.serverNameError.set('');
      this.serverEmailError.set('');
      this.serverPasswordError.set('');
      this.generalErrorMessage.set('');

      const { name, email, password } = this.registerFormModel();
      const trimmedName = name.trim();
      const trimmedEmail = email.trim();

      try {
        const createdUser = await firstValueFrom(
          this.authApi.register({ name: trimmedName, email: trimmedEmail, password }),
        );

        try {
          const token = await firstValueFrom(
            this.authApi.login({ email: trimmedEmail, password }),
          );
          this.sessionStore.startSession(token);
          this.currentUserStore.setCurrentUser(createdUser);
          await this.router.navigateByUrl(resolveReturnUrl(this.returnUrl()));
        } catch {
          await this.router.navigate(['/login']);
        }
      } catch (error) {
        const apiError = toApiError(error);
        if (apiError.status === 409) {
          this.serverEmailError.set('Este e-mail já está em uso.');
        } else if (apiError.status === 400) {
          if (apiError.fieldErrors['name']) {
            this.serverNameError.set(apiError.fieldErrors['name']);
          }
          if (apiError.fieldErrors['email']) {
            this.serverEmailError.set(apiError.fieldErrors['email']);
          }
          if (apiError.fieldErrors['password']) {
            this.serverPasswordError.set(apiError.fieldErrors['password']);
          }
          if (
            !apiError.fieldErrors['name'] &&
            !apiError.fieldErrors['email'] &&
            !apiError.fieldErrors['password']
          ) {
            this.generalErrorMessage.set(apiError.message);
          }
        } else {
          this.generalErrorMessage.set(apiError.message);
        }
      }
    });
  }
}
