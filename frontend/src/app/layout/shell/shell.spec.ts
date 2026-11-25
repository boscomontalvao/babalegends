import { Component } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, NavigationEnd, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { filter, firstValueFrom } from 'rxjs';

import { SessionStore } from '../../core/auth/session.store';
import { apiUrlInterceptor } from '../../core/http/api-url.interceptor';
import { HomeRedirect } from '../home-redirect';
import { Shell } from './shell';

@Component({ selector: 'app-dummy-group', template: '<p>Conteúdo do grupo</p>' })
class DummyGroup {}

@Component({ selector: 'app-dummy-new', template: '<p>Criar primeiro grupo</p>' })
class DummyNew {}

async function flushResources(): Promise<void> {
  await Promise.resolve();
  await Promise.resolve();
  TestBed.tick();
}

describe('Shell and HomeRedirect', () => {
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          {
            path: '',
            component: Shell,
            children: [
              { path: '', pathMatch: 'full', component: HomeRedirect },
              { path: 'groups/new', data: { title: 'Novo Grupo' }, component: DummyNew },
              { path: 'groups/:groupId', data: { title: 'Painel Geral' }, component: DummyGroup },
            ],
          },
        ]),
        provideHttpClient(withInterceptors([apiUrlInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    TestBed.inject(SessionStore).startSession('jwt-token');
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('redirects / to the first group when the user belongs to one', async () => {
    const harness = await RouterTestingHarness.create();
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/users/me').flush({
      id: 'u1',
      name: 'Ana Silva',
      email: 'ana@example.com',
      picture: null,
    });
    const redirected = firstValueFrom(
      router.events.pipe(filter((event) => event instanceof NavigationEnd)),
    );
    httpMock.expectOne('http://localhost:8080/groups').flush([
      {
        id: 'g-101',
        name: 'Pelada de Quinta',
        allowMemberScheduling: false,
        myRole: 'ADMIN',
      },
    ]);
    await flushResources();
    await redirected;
    TestBed.tick();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Ana Silva', picture: null, role: 'ADMIN' },
    ]);
    await harness.fixture.whenStable();

    expect(router.url).toBe('/groups/g-101');
    expect((harness.routeNativeElement as HTMLElement).textContent).toContain('Conteúdo do grupo');
  });

  it('redirects / to /groups/new when the user has no groups yet', async () => {
    const harness = await RouterTestingHarness.create();
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/users/me').flush({
      id: 'u1',
      name: 'Ana Silva',
      email: 'ana@example.com',
      picture: null,
    });
    httpMock.expectOne('http://localhost:8080/groups').flush([]);
    await harness.fixture.whenStable();

    expect(router.url).toBe('/groups/new');
    expect((harness.routeNativeElement as HTMLElement).textContent).toContain('Criar primeiro grupo');
  });

  it('shows the neutral 404 screen inside the shell for unknown group ids', async () => {
    const harness = await RouterTestingHarness.create();
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/groups/secret-id');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/users/me').flush({
      id: 'u1',
      name: 'Ana Silva',
      email: 'ana@example.com',
      picture: null,
    });
    httpMock.expectOne('http://localhost:8080/groups').flush([
      {
        id: 'g-101',
        name: 'Pelada de Quinta',
        allowMemberScheduling: false,
        myRole: 'ADMIN',
      },
    ]);
    await harness.fixture.whenStable();

    const text = (harness.routeNativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Página não encontrada');
    expect(text).not.toContain('Conteúdo do grupo');
  });
});
