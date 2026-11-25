import { Component, inject, input, signal } from '@angular/core';
import { FormField, email, form, required, submit } from '@angular/forms/signals';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { AuthApi } from '../../../core/auth/auth.api';
import { SessionStore } from '../../../core/auth/session.store';
import { toApiError } from '../../../core/http/api-error';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-login',
  imports: [FormField, Icon],
  templateUrl: './login.html',
})
export class Login {
  private readonly authApi = inject(AuthApi);
  private readonly sessionStore = inject(SessionStore);
  private readonly router = inject(Router);

  /** Bound from the `returnUrl` query param. */
  public readonly returnUrl = input<string>();

  protected readonly loginCredentials = signal({ email: '', password: '' });
  protected readonly loginForm = form(this.loginCredentials, (path) => {
    required(path.email, { message: 'Informe o e-mail.' });
    email(path.email, { message: 'Informe um e-mail válido.' });
    required(path.password, { message: 'Informe a senha.' });
  });
  protected readonly errorMessage = signal('');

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
        await this.router.navigateByUrl(this.resolveReturnUrl(this.returnUrl()));
      } catch (error) {
        const { status, message } = toApiError(error);
        this.errorMessage.set(status === 401 ? 'E-mail ou senha inválidos.' : message);
      }
    });
  }

  /** Only paths inside the app are accepted as `returnUrl` (no open redirect). */
  private resolveReturnUrl(returnUrl: string | undefined): string {
    return returnUrl?.startsWith('/') && !returnUrl.startsWith('//') ? returnUrl : '/';
  }
}
