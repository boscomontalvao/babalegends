import { Component, inject } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { SessionStore } from '../../../core/auth/session.store';
import { apiUrlInterceptor } from '../../../core/http/api-url.interceptor';
import { CurrentGroup } from './current-group';

@Component({
  selector: 'app-group-probe',
  template: '{{ currentGroup.group()?.name ?? "none" }}',
})
class GroupProbe {
  protected readonly currentGroup = inject(CurrentGroup);
}

async function flushResources(): Promise<void> {
  await Promise.resolve();
  await Promise.resolve();
  TestBed.tick();
}

describe('CurrentGroup', () => {
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'groups/:groupId', component: GroupProbe }]),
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

  it('derives the active group, role and member count from the URL and flags unknown ids as notFound', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups').flush([
      {
        id: 'g-101',
        name: 'Pelada de Quinta',
        allowMemberScheduling: false,
        myRole: 'ADMIN',
      },
    ]);
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Ana Silva', picture: null, role: 'ADMIN' },
      { userId: 'u2', name: 'Eduardo Lima', picture: null, role: 'MEMBER' },
    ]);
    await harness.fixture.whenStable();

    const currentGroup = TestBed.inject(CurrentGroup);
    expect(currentGroup.group()?.name).toBe('Pelada de Quinta');
    expect(currentGroup.isAdmin()).toBe(true);
    expect(currentGroup.memberCount()).toBe(2);
    expect(currentGroup.notFound()).toBe(false);

    await harness.navigateByUrl('/groups/unknown-group', GroupProbe);
    await harness.fixture.whenStable();

    expect(currentGroup.group()).toBeUndefined();
    expect(currentGroup.notFound()).toBe(true);
  });
});
