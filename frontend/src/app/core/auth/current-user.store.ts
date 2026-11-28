import { computed, inject, Service } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';

import { AuthApi } from 'app/core/auth/auth.api';
import { SessionStore } from 'app/core/auth/session.store';

@Service()
export class CurrentUserStore {
  private readonly authApi = inject(AuthApi);
  private readonly sessionStore = inject(SessionStore);

  private readonly currentUserResource = rxResource({
    params: this.sessionStore.token,
    stream: () => this.authApi.getCurrentUser(),
  });

  public readonly user = computed(() =>
    this.currentUserResource.hasValue() ? this.currentUserResource.value() : undefined,
  );
}
