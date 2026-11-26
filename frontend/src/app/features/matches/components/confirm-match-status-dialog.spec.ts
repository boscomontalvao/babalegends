import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { apiUrlInterceptor } from '../../../core/http/api-url.interceptor';
import { errorInterceptor } from '../../../core/http/error.interceptor';
import { Match } from '../data-access/match.model';
import { ConfirmMatchStatusDialog } from './confirm-match-status-dialog';

describe('ConfirmMatchStatusDialog', () => {
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([apiUrlInterceptor, errorInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('renders complete confirmation (47:2), allows Voltar without request, and completes on confirm', async () => {
    const fixture = TestBed.createComponent(ConfirmMatchStatusDialog);
    const updatedMatches: Match[] = [];
    fixture.componentInstance.matchUpdated.subscribe((match) => updatedMatches.push(match));
    await fixture.whenStable();

    fixture.componentInstance.openDialog('m-201', 'complete');
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    const dialog = host.querySelector('dialog') as HTMLDialogElement;
    expect(dialog.open).toBe(true);
    expect(host.textContent).toContain('Concluir partida?');
    expect(host.textContent).toContain(
      'A votação abre por 48h e os jogadores confirmados poderão avaliar uns aos outros. Essa ação não pode ser desfeita.',
    );

    const backButton = Array.from(host.querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Voltar'),
    ) as HTMLButtonElement;
    backButton.click();
    fixture.detectChanges();
    expect(dialog.open).toBe(false);

    fixture.componentInstance.openDialog('m-201', 'complete');
    fixture.detectChanges();

    const confirmButton = Array.from(host.querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Concluir partida'),
    ) as HTMLButtonElement;
    expect(confirmButton.className).toContain('bg-success');

    confirmButton.click();
    await Promise.resolve();

    const req = httpMock.expectOne('http://localhost:8080/matches/m-201/complete');
    expect(req.request.method).toBe('POST');
    req.flush({
      id: 'm-201',
      groupId: 'g-101',
      scheduledAt: '2026-11-26T20:00:00',
      location: 'Society Gol de Placa',
      slots: 10,
      status: 'COMPLETED',
      confirmedCount: 10,
    });
    await fixture.whenStable();

    expect(dialog.open).toBe(false);
    expect(updatedMatches).toHaveLength(1);
    expect(updatedMatches[0].status).toBe('COMPLETED');
  });

  it('renders cancel confirmation (47:417) and sends cancel request on confirm', async () => {
    const fixture = TestBed.createComponent(ConfirmMatchStatusDialog);
    const updatedMatches: Match[] = [];
    fixture.componentInstance.matchUpdated.subscribe((match) => updatedMatches.push(match));
    await fixture.whenStable();

    fixture.componentInstance.openDialog('m-201', 'cancel');
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    const dialog = host.querySelector('dialog') as HTMLDialogElement;
    expect(dialog.open).toBe(true);
    expect(host.textContent).toContain('Cancelar partida?');
    expect(host.textContent).toContain(
      'Os jogadores não poderão mais responder à presença. Essa ação não pode ser desfeita.',
    );

    const confirmButton = Array.from(host.querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Cancelar partida'),
    ) as HTMLButtonElement;
    expect(confirmButton.className).toContain('bg-danger');

    confirmButton.click();
    await Promise.resolve();

    const req = httpMock.expectOne('http://localhost:8080/matches/m-201/cancel');
    expect(req.request.method).toBe('POST');
    req.flush({
      id: 'm-201',
      groupId: 'g-101',
      scheduledAt: '2026-11-26T20:00:00',
      location: 'Society Gol de Placa',
      slots: 10,
      status: 'CANCELLED',
      confirmedCount: 10,
    });
    await fixture.whenStable();

    expect(dialog.open).toBe(false);
    expect(updatedMatches).toHaveLength(1);
    expect(updatedMatches[0].status).toBe('CANCELLED');
  });

  it('keeps dialog open and shows exact backend message when completion fails with 409', async () => {
    const fixture = TestBed.createComponent(ConfirmMatchStatusDialog);
    await fixture.whenStable();

    fixture.componentInstance.openDialog('m-201', 'complete');
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    const dialog = host.querySelector('dialog') as HTMLDialogElement;
    const confirmButton = Array.from(host.querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Concluir partida'),
    ) as HTMLButtonElement;

    confirmButton.click();
    await Promise.resolve();

    httpMock.expectOne('http://localhost:8080/matches/m-201/complete').flush(
      { detail: "Cannot complete a match that hasn't happened yet" },
      { status: 409, statusText: 'Conflict' },
    );
    await fixture.whenStable();

    expect(dialog.open).toBe(true);
    expect(host.textContent).toContain("Cannot complete a match that hasn't happened yet");
  });
});
