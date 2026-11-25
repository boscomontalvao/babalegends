import { Component } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { SessionStore } from '../../../core/auth/session.store';
import { apiUrlInterceptor } from '../../../core/http/api-url.interceptor';
import { CreateGroup } from './create-group';

@Component({ selector: 'app-dummy-group-view', template: '<p>Grupo selecionado</p>' })
class DummyGroupView {}

async function flushResources(): Promise<void> {
  await Promise.resolve();
  await Promise.resolve();
  TestBed.tick();
}

describe('CreateGroup cancel navigation', () => {
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter(
          [
            { path: '', component: DummyGroupView },
            { path: 'groups/new', component: CreateGroup },
            { path: 'groups/:groupId', component: DummyGroupView },
          ],
          withComponentInputBinding(),
        ),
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

  it('returns to the previously selected group when cancelling', async () => {
    const harness = await RouterTestingHarness.create();
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/groups/new?returnGroupId=g-202');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups').flush([
      { id: 'g-101', name: 'Grupo 1', allowMemberScheduling: false, myRole: 'ADMIN' },
      { id: 'g-202', name: 'Grupo 2', allowMemberScheduling: false, myRole: 'MEMBER' },
    ]);
    await harness.fixture.whenStable();

    const cancelLink = (harness.routeNativeElement as HTMLElement).querySelector('a');
    expect(cancelLink?.textContent).toContain('Cancelar');
    cancelLink?.click();
    await harness.fixture.whenStable();

    expect(router.url).toBe('/groups/g-202');
  });
});
