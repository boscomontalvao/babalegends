import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { SessionStore } from '../../core/auth/session.store';
import { apiUrlInterceptor } from '../../core/http/api-url.interceptor';
import { Dashboard } from './dashboard';
import { formatTimeUntilMatch, getGreetingByHour } from './dashboard-text';

async function flushResources(): Promise<void> {
  await Promise.resolve();
  await Promise.resolve();
  TestBed.tick();
}

describe('dashboard-text helpers', () => {
  it('returns the right Portuguese greeting by hour of day', () => {
    expect(getGreetingByHour(8)).toBe('Bom dia');
    expect(getGreetingByHour(14)).toBe('Boa tarde');
    expect(getGreetingByHour(20)).toBe('Boa noite');
    expect(getGreetingByHour(2)).toBe('Boa noite');
  });

  it('formats countdowns clearly in days, hours and minutes', () => {
    const currentDate = new Date(2026, 10, 24, 16, 0, 0);
    expect(formatTimeUntilMatch(new Date(2026, 10, 26, 20, 0, 0), currentDate)).toBe(
      'Em 2 dias e 4 horas',
    );
    expect(formatTimeUntilMatch(new Date(2026, 10, 24, 19, 30, 0), currentDate)).toBe(
      'Em 3 horas e 30 minutos',
    );
    expect(formatTimeUntilMatch(new Date(2026, 10, 24, 15, 0, 0), currentDate)).toBe(
      'Horário da partida já chegou',
    );
  });
});

describe('Dashboard', () => {
  let httpMock: HttpTestingController;

  beforeEach(() => {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date(2026, 10, 25, 14, 0, 0));
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'groups/:groupId', component: Dashboard }]),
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
    vi.useRealTimers();
  });

  it('renders KPIs, attendance lists and recent matches, hiding admin actions from members', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups').flush([
      {
        id: 'g-101',
        name: 'Pelada de Quinta',
        allowMemberScheduling: false,
        myRole: 'MEMBER',
      },
    ]);
    httpMock.expectOne('http://localhost:8080/users/me').flush({
      id: 'u5',
      name: 'Eduardo Lima',
      email: 'eduardo@example.com',
      picture: null,
    });
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Ana Silva', picture: null, role: 'ADMIN' },
      { userId: 'u5', name: 'Eduardo Lima', picture: null, role: 'MEMBER' },
    ]);
    httpMock.expectOne('http://localhost:8080/groups/g-101/matches').flush([
      {
        id: 'm-next',
        groupId: 'g-101',
        scheduledAt: '2026-11-26T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 7,
      },
      {
        id: 'm-past',
        groupId: 'g-101',
        scheduledAt: '2026-11-19T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'COMPLETED',
        confirmedCount: 10,
      },
    ]);
    await flushResources();

    httpMock.expectOne('http://localhost:8080/matches/m-next').flush({
      match: {
        id: 'm-next',
        groupId: 'g-101',
        scheduledAt: '2026-11-26T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 7,
      },
      myStatus: 'CONFIRMED',
      attendances: [
        {
          userId: 'u5',
          name: 'Eduardo Lima',
          picture: 'http://localhost:8080/uploads/profiles/u5.jpg',
          status: 'CONFIRMED',
          respondedAt: '2026-11-24T12:00:00Z',
        },
        {
          userId: 'u9',
          name: 'Igor Pereira',
          picture: null,
          status: 'PENDING',
          respondedAt: null,
        },
        {
          userId: 'u10',
          name: 'Joao Ferreira',
          picture: null,
          status: 'DECLINED',
          respondedAt: '2026-11-24T13:00:00Z',
        },
      ],
    });
    await harness.fixture.whenStable();

    const text = (harness.routeNativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Eduardo');
    expect(text).toContain('Pelada de Quinta');
    expect(text).toContain('Quinta, 20:00');
    expect(text).toContain('Society Gol de Placa');
    expect(text).toContain('70% preenchido');
    expect(text).toContain('Eduardo Lima');
    expect(text).toContain('Igor Pereira');
    expect(text).toContain('Joao Ferreira');
    expect(text).toContain('Concluída');
    expect(text).not.toContain('Sortear times');
    expect(text).not.toContain('Adicionar membro');
    expect(text).not.toContain('Agendar partida');
  });

  it('shows Sortear times to admins and disables it while confirmed players are fewer than 10', async () => {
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
    httpMock.expectOne('http://localhost:8080/users/me').flush({
      id: 'u1',
      name: 'Ana Silva',
      email: 'ana@example.com',
      picture: null,
    });
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Ana Silva', picture: null, role: 'ADMIN' },
    ]);
    httpMock.expectOne('http://localhost:8080/groups/g-101/matches').flush([
      {
        id: 'm-next',
        groupId: 'g-101',
        scheduledAt: '2026-11-26T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 7,
      },
    ]);
    await flushResources();

    httpMock.expectOne('http://localhost:8080/matches/m-next').flush({
      match: {
        id: 'm-next',
        groupId: 'g-101',
        scheduledAt: '2026-11-26T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 7,
      },
      myStatus: 'CONFIRMED',
      attendances: [],
    });
    await harness.fixture.whenStable();

    const host = harness.routeNativeElement as HTMLElement;
    const drawButton = Array.from(host.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Sortear times'),
    );
    expect(drawButton).toBeDefined();
    expect(drawButton?.disabled).toBe(true);
    expect(host.textContent).toContain('Precisa de ao menos 10 confirmados');
    expect(host.textContent).toContain('Adicionar membro');
    expect(host.textContent).toContain('Agendar partida');
  });

  it('excludes past SCHEDULED matches from nextMatch and lets organizers complete or cancel them', async () => {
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
    httpMock.expectOne('http://localhost:8080/users/me').flush({
      id: 'u1',
      name: 'Ana Silva',
      email: 'ana@example.com',
      picture: null,
    });
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Ana Silva', picture: null, role: 'ADMIN' },
    ]);
    httpMock.expectOne('http://localhost:8080/groups/g-101/matches').flush([
      {
        id: 'm-overdue',
        groupId: 'g-101',
        scheduledAt: '2026-11-05T21:06:48',
        location: 'Arena Teste OSIV - Quadra 2',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 10,
      },
    ]);
    await flushResources();
    await harness.fixture.whenStable();

    const host = harness.routeNativeElement as HTMLElement;
    expect(host.textContent).toContain('Sem partida agendada');
    expect(host.textContent).toContain('Partida aguardando encerramento');
    expect(host.textContent).toContain('Arena Teste OSIV - Quadra 2');
    expect(host.textContent).not.toContain('Sortear times');

    const completeButton = Array.from(
      host.querySelectorAll<HTMLButtonElement>('app-overdue-matches li button'),
    ).find((b) => b.textContent?.includes('Concluir partida'));
    const cancelButton = Array.from(
      host.querySelectorAll<HTMLButtonElement>('app-overdue-matches li button'),
    ).find((b) => b.textContent?.includes('Cancelar partida'));
    expect(completeButton).toBeDefined();
    expect(cancelButton).toBeDefined();

    completeButton?.click();
    await harness.fixture.whenStable();

    const confirmDialog = host.querySelector(
      'app-confirm-match-status-dialog dialog',
    ) as HTMLDialogElement;
    expect(confirmDialog.open).toBe(true);
    expect(confirmDialog.textContent).toContain('Concluir partida?');

    const modalConfirmButton = Array.from(confirmDialog.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Concluir partida'),
    );
    modalConfirmButton?.click();
    await flushResources();

    const completeReq = httpMock.expectOne('http://localhost:8080/matches/m-overdue/complete');
    expect(completeReq.request.method).toBe('POST');
    completeReq.flush({
      id: 'm-overdue',
      groupId: 'g-101',
      scheduledAt: '2026-11-05T21:06:48',
      location: 'Arena Teste OSIV - Quadra 2',
      slots: 10,
      status: 'COMPLETED',
      confirmedCount: 10,
    });
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/matches').flush([
      {
        id: 'm-overdue',
        groupId: 'g-101',
        scheduledAt: '2026-11-05T21:06:48',
        location: 'Arena Teste OSIV - Quadra 2',
        slots: 10,
        status: 'COMPLETED',
        confirmedCount: 10,
      },
    ]);
    await harness.fixture.whenStable();

    expect(host.textContent).not.toContain('Partida aguardando encerramento');
    expect(host.textContent).toContain('Concluída');
  });

  it('shows overdue SCHEDULED match as pending without action buttons for regular members', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups').flush([
      {
        id: 'g-101',
        name: 'Pelada de Quinta',
        allowMemberScheduling: false,
        myRole: 'MEMBER',
      },
    ]);
    httpMock.expectOne('http://localhost:8080/users/me').flush({
      id: 'u5',
      name: 'Eduardo Lima',
      email: 'eduardo@example.com',
      picture: null,
    });
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u5', name: 'Eduardo Lima', picture: null, role: 'MEMBER' },
    ]);
    httpMock.expectOne('http://localhost:8080/groups/g-101/matches').flush([
      {
        id: 'm-overdue',
        groupId: 'g-101',
        scheduledAt: '2026-11-05T21:06:48',
        location: 'Arena Teste OSIV - Quadra 2',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 10,
      },
    ]);
    await flushResources();
    await harness.fixture.whenStable();

    const host = harness.routeNativeElement as HTMLElement;
    expect(host.textContent).toContain('Partida aguardando encerramento');
    expect(host.textContent).toContain('Pendente');
    expect(host.textContent).not.toContain('Concluir partida');
    expect(host.textContent).not.toContain('Cancelar partida');
  });

  it('includes day and month in Próximo baba when the match falls outside the current week', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups').flush([
      {
        id: 'g-101',
        name: 'Pelada de Quinta',
        allowMemberScheduling: false,
        myRole: 'MEMBER',
      },
    ]);
    httpMock.expectOne('http://localhost:8080/users/me').flush({
      id: 'u5',
      name: 'Eduardo Lima',
      email: 'eduardo@example.com',
      picture: null,
    });
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u5', name: 'Eduardo Lima', picture: null, role: 'MEMBER' },
    ]);
    httpMock.expectOne('http://localhost:8080/groups/g-101/matches').flush([
      {
        id: 'm-next-week',
        groupId: 'g-101',
        scheduledAt: '2026-12-03T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 5,
      },
    ]);
    await flushResources();

    httpMock.expectOne('http://localhost:8080/matches/m-next-week').flush({
      match: {
        id: 'm-next-week',
        groupId: 'g-101',
        scheduledAt: '2026-12-03T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 5,
      },
      myStatus: 'CONFIRMED',
      attendances: [],
    });
    await harness.fixture.whenStable();

    const text = (harness.routeNativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Quinta, 03 Dez · 20:00');
    expect(text).toContain('Quinta-feira, 03 Dez · 20:00 · Society Gol de Placa');
  });
});
