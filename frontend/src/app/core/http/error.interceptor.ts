import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { SessionStore } from 'app/core/auth/session.store';
import { toApiError } from 'app/core/http/api-error';
import { API_BASE_URL, isAuthUrl } from 'app/core/http/api-url';

/**
 * Turns every failed request into an `ApiError` and handles the one status that is global:
 * 401 on a protected endpoint means the session is gone, so it is cleared and the user goes to login.
 * A 401 on `/auth/login` just means wrong credentials, and the login page shows that.
 * 403, 404, 409 and the rest are contextual and left to each screen.
 */
export const errorInterceptor: HttpInterceptorFn = (request, next) => {
  const sessionStore = inject(SessionStore);
  const apiBaseUrl = inject(API_BASE_URL);

  return next(request).pipe(
    catchError((error: unknown) => {
      const apiError = toApiError(error);
      if (apiError.status === 401 && !isAuthUrl(request.url, apiBaseUrl)) {
        sessionStore.signOut({ rememberLocation: true });
      }
      return throwError(() => apiError);
    }),
  );
};
