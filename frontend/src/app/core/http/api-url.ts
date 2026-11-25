import { InjectionToken } from '@angular/core';

import { environment } from '../../../environments/environment';

function trimTrailingSlash(url: string): string {
  return url.endsWith('/') ? url.slice(0, -1) : url;
}

export const API_BASE_URL = new InjectionToken<string>('API_BASE_URL', {
  providedIn: 'root',
  factory: () => trimTrailingSlash(environment.apiBaseUrl),
});

export function isApiUrl(url: string, baseUrl: string): boolean {
  return url.startsWith(`${baseUrl}/`);
}

export function isAuthUrl(url: string, baseUrl: string): boolean {
  return url.startsWith(`${baseUrl}/auth/`);
}
