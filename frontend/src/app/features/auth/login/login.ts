import { Component, computed, inject, input, signal } from '@angular/core';
import { FormField, form, submit, validate } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { AuthApi } from 'app/core/auth/auth.api';
import { SessionStore } from 'app/core/auth/session.store';
import { toApiError } from 'app/core/http/api-error';
import { AuthShell } from 'app/features/auth/components/auth-shell';
import { resolveReturnUrl } from 'app/features/auth/utils/resolve-return-url';
import { Icon } from 'app/shared/icon/icon';

@Component({
  selector: 'app-login',
  imports: [AuthShell, FormField, Icon, RouterLink],
  templateUrl: './login.html',
})
export class Login {
  private readonly EMAIL_MAX_LENGTH = 150;
  private readonly EMAIL_PATTERN = /^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\.)+[A-Za-z]{2,}$/;

  private readonly authApi = inject(AuthApi);
  private readonly sessionStore = inject(SessionStore);
  private readonly router = inject(Router);

  /** Bound from the `returnUrl` query param. */
  public readonly returnUrl = input<string>();

  protected readonly loginCredentials = signal({ email: '', password: '' });
  protected readonly loginForm = form(this.loginCredentials, (path) => {
    validate(path.email, ({ value }) => {
      const trimmedEmail = value().trim();
      if (trimmedEmail.length === 0) {
        return { kind: 'required', message: 'Informe o e-mail.' };
      }
      if (trimmedEmail.length > this.EMAIL_MAX_LENGTH || !this.EMAIL_PATTERN.test(trimmedEmail)) {
        return { kind: 'email', message: 'Informe um e-mail válido.' };
      }
      return undefined;
    });

    validate(path.password, ({ value }) =>
      value().length === 0 ? { kind: 'required', message: 'Informe a senha.' } : undefined,
    );
  });

  protected readonly isPasswordVisible = signal(false);
  protected readonly errorMessage = signal('');

  protected readonly emailErrorMessage = computed(() => {
    const emailField = this.loginForm.email();
    return emailField.touched() && emailField.invalid()
      ? (emailField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly passwordErrorMessage = computed(() => {
    const passwordField = this.loginForm.password();
    return passwordField.touched() && passwordField.invalid()
      ? (passwordField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly canSubmitLogin = computed(
    () => !this.loginForm().invalid() && !this.loginForm().submitting(),
  );

  protected togglePasswordVisibility(): void {
    this.isPasswordVisible.update((visible) => !visible);
  }

  protected clearServerError(): void {
    if (this.errorMessage()) {
      this.errorMessage.set('');
    }
  }

  protected async submitLogin(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.loginForm, async () => {
      this.errorMessage.set('');
      try {
        const { email: emailAddress, password } = this.loginCredentials();
        const token = await firstValueFrom(
          this.authApi.login({ email: emailAddress.trim(), password }),
        );
        this.sessionStore.startSession(token);
        await this.router.navigateByUrl(resolveReturnUrl(this.returnUrl()));
      } catch (error) {
        const { status, message } = toApiError(error);
        this.errorMessage.set(status === 401 ? 'E-mail ou senha inválidos.' : message);
      }
    });
  }
}
