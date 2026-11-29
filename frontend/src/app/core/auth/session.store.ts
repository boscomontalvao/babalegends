import { DOCUMENT } from '@angular/common';
import { computed, inject, Service, signal } from '@angular/core';
import { Router } from '@angular/router';

@Service()
export class SessionStore {
  private readonly TOKEN_STORAGE_KEY = 'babalegends.token';

  private readonly router = inject(Router);
  private readonly localStorage = inject(DOCUMENT).defaultView?.localStorage;
  private readonly tokenSignal = signal<string | undefined>(
    this.localStorage?.getItem(this.TOKEN_STORAGE_KEY) ?? undefined,
  );

  public readonly token = this.tokenSignal.asReadonly();
  public readonly isAuthenticated = computed(() => this.tokenSignal() !== undefined);

  public startSession(token: string): void {
    this.localStorage?.setItem(this.TOKEN_STORAGE_KEY, token);
    this.tokenSignal.set(token);
  }

  public signOut(options: { rememberLocation?: boolean } = {}): void {
    this.localStorage?.removeItem(this.TOKEN_STORAGE_KEY);
    this.tokenSignal.set(undefined);

    const currentUrl = this.router.url;
    const returnUrl =
      options.rememberLocation &&
      currentUrl !== '/' &&
      !currentUrl.startsWith('/login') &&
      !currentUrl.startsWith('/register')
        ? currentUrl
        : undefined;
    void this.router.navigate(['/login'], { queryParams: returnUrl ? { returnUrl } : {} });
  }
}
