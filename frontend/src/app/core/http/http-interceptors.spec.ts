import { ApplicationRef } from '@angular/core';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { authInterceptor } from '../auth/auth.interceptor';
import { SessionStore } from '../auth/session.store';
import { ApiError } from './api-error';
import { apiUrlInterceptor } from './api-url.interceptor';
import { errorInterceptor } from './error.interceptor';

describe('HTTP interceptors and ApiError', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let sessionStore: SessionStore;
  let router: Router;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'login', children: [] },
          { path: 'groups/:groupId', children: [] },
        ]),
        provideHttpClient(
          withInterceptors([apiUrlInterceptor, authInterceptor, errorInterceptor]),
        ),
        provideHttpClientTesting(),
      ],
    });

    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    sessionStore = TestBed.inject(SessionStore);
    router = TestBed.inject(Router);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('prefixes API paths with the backend base URL and attaches Bearer token to protected endpoints', async () => {
    sessionStore.startSession('jwt-123');

    const groupsRequestPromise = firstValueFrom(http.get('/groups'));
    const groupsRequest = httpMock.expectOne('http://localhost:8080/groups');

    expect(groupsRequest.request.headers.get('Authorization')).toBe('Bearer jwt-123');
    groupsRequest.flush([]);
    await groupsRequestPromise;
  });

  it('never sends the token to /auth endpoints or external URLs', async () => {
    sessionStore.startSession('jwt-123');

    const loginPromise = firstValueFrom(http.post('/auth/login', {}, { responseType: 'text' }));
    const loginRequest = httpMock.expectOne('http://localhost:8080/auth/login');
    expect(loginRequest.request.headers.has('Authorization')).toBe(false);
    loginRequest.flush('ok');

    const externalPromise = firstValueFrom(http.get('https://example.com/public'));
    const externalRequest = httpMock.expectOne('https://example.com/public');
    expect(externalRequest.request.headers.has('Authorization')).toBe(false);
    externalRequest.flush({});

    await Promise.all([loginPromise, externalPromise]);
  });

  it('clears the session and redirects to /login on 401 from protected endpoints', async () => {
    sessionStore.startSession('expired-jwt');
    await router.navigateByUrl('/groups/g1');

    const groupsRequestPromise = firstValueFrom(http.get('/groups'));
    const groupsRequest = httpMock.expectOne('http://localhost:8080/groups');
    groupsRequest.flush({ detail: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });

    await expect(groupsRequestPromise).rejects.toBeInstanceOf(ApiError);
    await TestBed.inject(ApplicationRef).whenStable();
    expect(sessionStore.isAuthenticated()).toBe(false);
    expect(router.url).toContain('/login');
  });

  it('does not sign out on 401 from /auth/login', async () => {
    const loginPromise = firstValueFrom(http.post('/auth/login', {}, { responseType: 'text' }));
    const loginRequest = httpMock.expectOne('http://localhost:8080/auth/login');
    loginRequest.flush(
      { detail: 'Invalid credentials' },
      { status: 401, statusText: 'Unauthorized' },
    );

    await expect(loginPromise).rejects.toMatchObject({ status: 401 });
    expect(router.url).toBe('/');
  });

  it('preserves the backend detail message on 409 and field errors on 400, while hiding 404 details', async () => {
    const conflictPromise = firstValueFrom(http.post('/matches/m1/attendance/me', {}));
    httpMock
      .expectOne('http://localhost:8080/matches/m1/attendance/me')
      .flush({ detail: 'Partida lotada' }, { status: 409, statusText: 'Conflict' });
    await expect(conflictPromise).rejects.toMatchObject({
      status: 409,
      message: 'Partida lotada',
    });

    const badRequestPromise = firstValueFrom(http.post('/groups', {}));
    httpMock.expectOne('http://localhost:8080/groups').flush(
      { detail: 'Validation failed', errors: { name: 'Name is required' } },
      { status: 400, statusText: 'Bad Request' },
    );
    await expect(badRequestPromise).rejects.toMatchObject({
      status: 400,
      fieldErrors: { name: 'Name is required' },
    });

    const notFoundPromise = firstValueFrom(http.get('/groups/secret'));
    httpMock
      .expectOne('http://localhost:8080/groups/secret')
      .flush({ detail: 'Group exists but user is not a member' }, { status: 404, statusText: 'Not Found' });
    await expect(notFoundPromise).rejects.toMatchObject({
      status: 404,
      message: 'Não encontrado.',
    });
  });
});
