import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { API_BASE_URL } from 'app/core/http/api-url';

/** Services request paths like `/groups`; this prefixes them with the API base path. */
export const apiUrlInterceptor: HttpInterceptorFn = (request, next) => {
  const apiBaseUrl = inject(API_BASE_URL);
  return next(
    request.url.startsWith('/') ? request.clone({ url: `${apiBaseUrl}${request.url}` }) : request,
  );
};
