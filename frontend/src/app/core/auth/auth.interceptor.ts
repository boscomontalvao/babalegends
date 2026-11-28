import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { API_BASE_URL, isApiUrl, isAuthUrl } from 'app/core/http/api-url';
import { SessionStore } from 'app/core/auth/session.store';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const apiBaseUrl = inject(API_BASE_URL);
  const token = inject(SessionStore).token();

  if (!token || !isApiUrl(request.url, apiBaseUrl) || isAuthUrl(request.url, apiBaseUrl)) {
    return next(request);
  }
  return next(request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
};
