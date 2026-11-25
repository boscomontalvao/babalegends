import { Component } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { firstValueFrom } from 'rxjs';

import { apiUrlInterceptor } from '../http/api-url.interceptor';
import { AuthApi } from './auth.api';
import { authGuard, guestGuard } from './auth.guard';
import { SessionStore } from './session.store';

@Component({ selector: 'app-dummy-login', template: 'login' })
class DummyLogin {}

@Component({ selector: 'app-dummy-protected', template: 'protected' })
class DummyProtected {}

describe('AuthApi, SessionStore and guards', () => {
  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'login', canActivate: [guestGuard], component: DummyLogin },
          { path: 'groups/:groupId', canActivate: [authGuard], component: DummyProtected },
          { path: '', canActivate: [authGuard], component: DummyProtected },
        ]),
        provideHttpClient(withInterceptors([apiUrlInterceptor])),
        provideHttpClientTesting(),
      ],
    });
  });

  afterEach(() => {
    TestBed.inject(HttpTestingController).verify();
    localStorage.clear();
  });

  it('extracts the JWT from the Authorization header on login', async () => {
    const authApi = TestBed.inject(AuthApi);
    const httpMock = TestBed.inject(HttpTestingController);

    const tokenPromise = firstValueFrom(
      authApi.login({ email: 'ana@example.com', password: 'password123' }),
    );
    const loginRequest = httpMock.expectOne('http://localhost:8080/auth/login');
    loginRequest.flush('Login Sucefull', { headers: { Authorization: 'Bearer jwt-token-abc' } });

    await expect(tokenPromise).resolves.toBe('jwt-token-abc');
  });

  it('persists the token in localStorage and guards routes accordingly', async () => {
    const harness = await RouterTestingHarness.create();
    const router = TestBed.inject(Router);
    const sessionStore = TestBed.inject(SessionStore);

    await harness.navigateByUrl('/groups/101');
    expect(router.url).toBe('/login?returnUrl=%2Fgroups%2F101');

    sessionStore.startSession('jwt-persisted');
    expect(localStorage.getItem('babalegends.token')).toBe('jwt-persisted');

    await harness.navigateByUrl('/groups/101');
    expect(router.url).toBe('/groups/101');

    await harness.navigateByUrl('/login');
    expect(router.url).toBe('/');
  });
});
