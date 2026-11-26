import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { SessionStore } from '../../../core/auth/session.store';
import { apiUrlInterceptor } from '../../../core/http/api-url.interceptor';
import { errorInterceptor } from '../../../core/http/error.interceptor';
import { Shell } from '../../../layout/shell/shell';
import { MatchDetail } from './match-detail';
import { formatRespondedAtInstant, formatVotingOpenBanner } from './match-detail-text';

async function flushResources(): Promise<void> {
  await Promise.resolve();
  await Promise.resolve();
  TestBed.tick();
}

describe('match-detail-text helpers', () => {
  it('formats respondedAt instants or returns "-" when null', () => {
    expect(formatRespondedAtInstant(null)).toBe('-');
    const localSample = new Date(2026, 10, 22, 14, 30, 0).toISOString();
    expect(formatRespondedAtInstant(localSample)).toBe('22/11, 14:30');
  });

  it('formats the open voting window banner and hides it when closed or expired', () => {
    const now = new Date('2026-11-27T08:00:00Z');
    expect(formatVotingOpenBanner(true, '2026-11-28T20:00:00Z', now)).toBe(
      'Votação aberta por mais 36h. As notas são anônimas.',
    );
    expect(formatVotingOpenBanner(true, '2026-11-27T08:25:00Z', now)).toBe(
      'Votação aberta por mais 25min. As notas são anônimas.',
    );
    expect(formatVotingOpenBanner(false, '2026-11-28T20:00:00Z', now)).toBeUndefined();
    expect(formatVotingOpenBanner(true, '2026-11-27T07:00:00Z', now)).toBeUndefined();
  });
});

describe('MatchDetail', () => {
  let httpMock: HttpTestingController;

  beforeEach(() => {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date(2026, 10, 25, 14, 0, 0));
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          {
            path: '',
            component: Shell,
            children: [
              {
                path: 'groups/:groupId/matches/:matchId',
                data: { section: 'Partidas', title: 'Partida' },
                component: MatchDetail,
              },
            ],
          },
        ]),
        provideHttpClient(withInterceptors([apiUrlInterceptor, errorInterceptor])),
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

  function flushShellBootstrap(role: 'ADMIN' | 'MEMBER' = 'ADMIN'): void {
    httpMock.expectOne('http://localhost:8080/users/me').flush({
      id: 'u1',
      name: 'Eduardo Lima',
      email: 'eduardo@example.com',
      picture: null,
    });
    httpMock.expectOne('http://localhost:8080/groups').flush([
      {
        id: 'g-101',
        name: 'Pelada de Quinta',
        allowMemberScheduling: false,
        myRole: role,
      },
    ]);
  }

  it('renders scheduled match with fewer than 10 confirmed players and unavailable draw warning (22:422)', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101/matches/m-201');
    await flushResources();

    flushShellBootstrap('ADMIN');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Eduardo Lima', picture: null, role: 'ADMIN' },
    ]);
    httpMock.expectOne('http://localhost:8080/matches/m-201').flush({
      match: {
        id: 'm-201',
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
          userId: 'u1',
          name: 'Eduardo Lima',
          picture: null,
          status: 'CONFIRMED',
          respondedAt: new Date(2026, 10, 22, 14, 30, 0).toISOString(),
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
          respondedAt: new Date(2026, 10, 23, 14, 5, 0).toISOString(),
        },
      ],
    });
    httpMock.expectOne('http://localhost:8080/matches/m-201/teams').flush([]);
    await harness.fixture.whenStable();

    const host = harness.routeNativeElement as HTMLElement;
    const text = host.textContent ?? '';
    expect(text).toContain('Partidas');
    expect(text).toContain('Quinta, 26 Nov');
    expect(text).toContain('Quinta-feira, 26 Nov · 20:00');
    expect(text).toContain('Agendada');
    expect(text).toContain('7 de 10 vagas confirmadas');
    expect(text).not.toContain('Partida cheia');
    expect(text).toContain('Confirmado');
    expect(text).toContain('Pendente');
    expect(text).toContain('Recusou');
    expect(text).toContain('Sorteio indisponível');
    expect(text).toContain('Precisa de pelo menos 10 confirmados. Hoje são 7.');

    const editButton = Array.from(host.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Editar'),
    );
    const drawButton = Array.from(host.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Sortear times'),
    );
    expect(editButton?.disabled).toBe(false);
    expect(drawButton?.disabled).toBe(true);

    editButton?.click();
    await harness.fixture.whenStable();
    expect(host.querySelector('app-edit-match-dialog dialog')?.hasAttribute('open')).toBe(true);
    expect(host.textContent).toContain('Editar partida');
  });

  it('renders full scheduled match with drawn teams and lets admin redraw teams (22:2)', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101/matches/m-201');
    await flushResources();

    flushShellBootstrap('ADMIN');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Eduardo Lima', picture: null, role: 'ADMIN' },
    ]);
    httpMock.expectOne('http://localhost:8080/matches/m-201').flush({
      match: {
        id: 'm-201',
        groupId: 'g-101',
        scheduledAt: '2026-11-26T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 10,
      },
      myStatus: 'CONFIRMED',
      attendances: [],
    });
    httpMock.expectOne('http://localhost:8080/matches/m-201/teams').flush([
      {
        id: 't-a',
        name: 'A',
        averageRating: 65,
        players: [
          { userId: 'u1', name: 'Eduardo Lima', pictureUrl: null, rating: 75 },
          { userId: 'u8', name: 'Henrique Alves', pictureUrl: null, rating: 51 },
        ],
      },
      {
        id: 't-b',
        name: 'B',
        averageRating: 65,
        players: [{ userId: 'u2', name: 'Ana Silva', pictureUrl: null, rating: 73 }],
      },
    ]);
    await harness.fixture.whenStable();

    const host = harness.routeNativeElement as HTMLElement;
    const text = host.textContent ?? '';
    expect(text).toContain('Partida cheia');
    expect(text).toContain('10 de 10 vagas confirmadas');
    expect(text).toContain('Com 10 confirmados, só dá para 2 times.');
    expect(text).toContain('Times sorteados');
    expect(text).toContain('Equilibrados');
    expect(text).toContain('Time A');
    expect(text).toContain('Time B');
    expect(text).toContain('Média 65');

    const redrawButton = Array.from(host.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Sortear de novo'),
    );
    expect(redrawButton?.disabled).toBe(false);

    redrawButton?.click();
    await flushResources();

    const drawReq = httpMock.expectOne('http://localhost:8080/matches/m-201/teams/draw');
    expect(drawReq.request.method).toBe('POST');
    expect(drawReq.request.body).toEqual({ teamCount: 2 });
    drawReq.flush([
      {
        id: 't-a-2',
        name: 'A',
        averageRating: 66,
        players: [{ userId: 'u1', name: 'Eduardo Lima', pictureUrl: null, rating: 75 }],
      },
      {
        id: 't-b-2',
        name: 'B',
        averageRating: 64,
        players: [{ userId: 'u2', name: 'Ana Silva', pictureUrl: null, rating: 73 }],
      },
    ]);
    await flushResources();
    await harness.fixture.whenStable();

    expect(host.textContent).toContain('Média 66');
    expect(host.textContent).toContain('Média 64');
  });

  it('opens complete confirmation dialog (47:2) and shows backend conflict message as-is on 409', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101/matches/m-201');
    await flushResources();

    flushShellBootstrap('ADMIN');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Eduardo Lima', picture: null, role: 'ADMIN' },
    ]);
    httpMock.expectOne('http://localhost:8080/matches/m-201').flush({
      match: {
        id: 'm-201',
        groupId: 'g-101',
        scheduledAt: '2026-11-26T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 10,
      },
      myStatus: 'CONFIRMED',
      attendances: [],
    });
    httpMock.expectOne('http://localhost:8080/matches/m-201/teams').flush([]);
    await harness.fixture.whenStable();

    const host = harness.routeNativeElement as HTMLElement;
    const headerCompleteButton = Array.from(
      host.querySelectorAll<HTMLButtonElement>('section button'),
    ).find((b) => b.textContent?.includes('Concluir partida'));
    headerCompleteButton?.click();
    await harness.fixture.whenStable();

    const confirmDialog = host.querySelector(
      'app-confirm-match-status-dialog dialog',
    ) as HTMLDialogElement;
    expect(confirmDialog.open).toBe(true);
    expect(confirmDialog.textContent).toContain('Concluir partida?');
    expect(confirmDialog.textContent).toContain('A votação abre por 48h');

    const modalConfirmButton = Array.from(confirmDialog.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Concluir partida'),
    );
    modalConfirmButton?.click();
    await flushResources();

    httpMock.expectOne('http://localhost:8080/matches/m-201/complete').flush(
      { detail: "Cannot complete a match that hasn't happened yet" },
      { status: 409, statusText: 'Conflict' },
    );
    await flushResources();
    await harness.fixture.whenStable();

    expect(confirmDialog.open).toBe(true);
    expect(confirmDialog.textContent).toContain("Cannot complete a match that hasn't happened yet");
  });

  it('opens cancel confirmation dialog (47:417) and reloads match as Cancelada after confirming', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101/matches/m-201');
    await flushResources();

    flushShellBootstrap('ADMIN');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Eduardo Lima', picture: null, role: 'ADMIN' },
    ]);
    httpMock.expectOne('http://localhost:8080/matches/m-201').flush({
      match: {
        id: 'm-201',
        groupId: 'g-101',
        scheduledAt: '2026-11-26T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 10,
      },
      myStatus: 'CONFIRMED',
      attendances: [],
    });
    httpMock.expectOne('http://localhost:8080/matches/m-201/teams').flush([]);
    await harness.fixture.whenStable();

    const host = harness.routeNativeElement as HTMLElement;
    const headerCancelButton = Array.from(
      host.querySelectorAll<HTMLButtonElement>('section button'),
    ).find((b) => b.textContent?.includes('Cancelar partida'));
    headerCancelButton?.click();
    await harness.fixture.whenStable();

    const confirmDialog = host.querySelector(
      'app-confirm-match-status-dialog dialog',
    ) as HTMLDialogElement;
    expect(confirmDialog.open).toBe(true);
    expect(confirmDialog.textContent).toContain('Cancelar partida?');
    expect(confirmDialog.textContent).toContain(
      'Os jogadores não poderão mais responder à presença.',
    );

    const modalConfirmButton = Array.from(confirmDialog.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Cancelar partida'),
    );
    modalConfirmButton?.click();
    await flushResources();

    const cancelReq = httpMock.expectOne('http://localhost:8080/matches/m-201/cancel');
    expect(cancelReq.request.method).toBe('POST');
    cancelReq.flush({
      id: 'm-201',
      groupId: 'g-101',
      scheduledAt: '2026-11-26T20:00:00',
      location: 'Society Gol de Placa',
      slots: 10,
      status: 'CANCELLED',
      confirmedCount: 10,
    });
    await flushResources();

    httpMock.expectOne('http://localhost:8080/matches/m-201').flush({
      match: {
        id: 'm-201',
        groupId: 'g-101',
        scheduledAt: '2026-11-26T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'CANCELLED',
        confirmedCount: 10,
      },
      myStatus: 'CONFIRMED',
      attendances: [],
    });
    httpMock.expectOne('http://localhost:8080/matches/m-201/teams').flush([]);
    await harness.fixture.whenStable();

    expect(host.textContent).toContain('Cancelada');
    expect(host.textContent).not.toContain('Concluir partida');
  });

  it('renders completed match with anonymous voting banner and hides organizer controls (22:734)', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101/matches/m-201');
    await flushResources();

    flushShellBootstrap('ADMIN');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Eduardo Lima', picture: null, role: 'ADMIN' },
    ]);
    httpMock.expectOne('http://localhost:8080/matches/m-201').flush({
      match: {
        id: 'm-201',
        groupId: 'g-101',
        scheduledAt: '2026-11-24T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'COMPLETED',
        confirmedCount: 10,
      },
      myStatus: 'CONFIRMED',
      attendances: [],
    });
    httpMock.expectOne('http://localhost:8080/matches/m-201/teams').flush([
      {
        id: 't-a',
        name: 'A',
        averageRating: 65,
        players: [{ userId: 'u1', name: 'Eduardo Lima', pictureUrl: null, rating: 75 }],
      },
    ]);
    await flushResources();

    const closesIn36Hours = new Date(Date.now() + 36 * 3_600_000).toISOString();
    httpMock.expectOne('http://localhost:8080/matches/m-201/votes/me').flush({
      open: true,
      hasVoted: false,
      votingClosesAt: closesIn36Hours,
    });
    await harness.fixture.whenStable();

    const text = (harness.routeNativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Votação aberta por mais 36h. As notas são anônimas.');
    expect(text).toContain('Concluída');
    expect(text).toContain('Times sorteados');
    expect(text).not.toContain('Equilibrados');
    expect(text).not.toContain('Sorteio de times');
    expect(text).not.toContain('Concluir partida');
    expect(text).not.toContain('Cancelar partida');
  });

  it('shows "Times ainda não sorteados" instead of an error for members when teams list is empty', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101/matches/m-201');
    await flushResources();

    flushShellBootstrap('MEMBER');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Eduardo Lima', picture: null, role: 'MEMBER' },
    ]);
    httpMock.expectOne('http://localhost:8080/matches/m-201').flush({
      match: {
        id: 'm-201',
        groupId: 'g-101',
        scheduledAt: '2026-11-26T20:00:00',
        location: 'Society Gol de Placa',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 10,
      },
      myStatus: 'CONFIRMED',
      attendances: [],
    });
    httpMock.expectOne('http://localhost:8080/matches/m-201/teams').flush([]);
    await harness.fixture.whenStable();

    const text = (harness.routeNativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Times ainda não sorteados');
    expect(text).not.toContain('Sorteio de times');
    expect(text).not.toContain('Concluir partida');
  });

  it('shows neutral 404 screen when the match returns 404 or belongs to another group', async () => {
    const harness = await RouterTestingHarness.create();
    await TestBed.inject(Router).navigateByUrl('/groups/g-101/matches/m-other-group');
    await flushResources();

    flushShellBootstrap('ADMIN');
    await flushResources();

    httpMock.expectOne('http://localhost:8080/groups/g-101/members').flush([
      { userId: 'u1', name: 'Eduardo Lima', picture: null, role: 'ADMIN' },
    ]);
    httpMock.expectOne('http://localhost:8080/matches/m-other-group').flush({
      match: {
        id: 'm-other-group',
        groupId: 'g-999',
        scheduledAt: '2026-11-26T20:00:00',
        location: 'Campo Secreto',
        slots: 10,
        status: 'SCHEDULED',
        confirmedCount: 10,
      },
      myStatus: null,
      attendances: [],
    });
    httpMock.expectOne('http://localhost:8080/matches/m-other-group/teams').flush([]);
    await harness.fixture.whenStable();

    const text = (harness.routeNativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Página não encontrada');
    expect(text).not.toContain('Campo Secreto');
  });
});
