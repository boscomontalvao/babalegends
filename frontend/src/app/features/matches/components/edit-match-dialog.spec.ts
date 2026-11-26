import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { apiUrlInterceptor } from '../../../core/http/api-url.interceptor';
import { errorInterceptor } from '../../../core/http/error.interceptor';
import { Match } from '../data-access/match.model';
import { EditMatchDialog } from './edit-match-dialog';

describe('EditMatchDialog', () => {
  let httpMock: HttpTestingController;

  const sampleMatch: Match = {
    id: 'm-201',
    groupId: 'g-101',
    scheduledAt: '2026-11-26T20:00:00',
    location: 'Society Gol de Placa',
    slots: 10,
    status: 'SCHEDULED',
    confirmedCount: 10,
  };

  beforeEach(async () => {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date(2026, 10, 26, 12, 0, 0));

    await TestBed.configureTestingModule({
      imports: [EditMatchDialog],
      providers: [
        provideHttpClient(withInterceptors([apiUrlInterceptor, errorInterceptor])),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    vi.useRealTimers();
  });

  function setInputValue(input: HTMLInputElement, value: string): void {
    input.value = value;
    input.dispatchEvent(new Event('input', { bubbles: true }));
    input.dispatchEvent(new Event('blur', { bubbles: true }));
  }

  it('blocks slots below confirmedCount (43:7025) and sends only changed fields in PATCH (43:6545)', async () => {
    const fixture = TestBed.createComponent(EditMatchDialog);
    fixture.componentRef.setInput('match', sampleMatch);
    const updatedMatches: Match[] = [];
    fixture.componentInstance.matchUpdated.subscribe((match) => updatedMatches.push(match));
    await fixture.whenStable();

    fixture.componentInstance.openDialog();
    await fixture.whenStable();

    const root = fixture.nativeElement as HTMLElement;
    const formElement = root.querySelector<HTMLFormElement>('form')!;
    const submitButton = root.querySelector<HTMLButtonElement>('button[type="submit"]')!;
    const slotsInput = root.querySelector<HTMLInputElement>('#edit-match-slots')!;

    expect(root.textContent).toContain('Mínimo de 10, o número de confirmados hoje.');
    expect(submitButton.disabled).toBe(true);

    setInputValue(slotsInput, '8');
    await fixture.whenStable();

    expect(root.textContent).toContain('Vagas não pode ser menor que o número de confirmados (10).');
    expect(submitButton.disabled).toBe(true);

    setInputValue(slotsInput, '14');
    await fixture.whenStable();

    expect(root.textContent).not.toContain('Vagas não pode ser menor');
    expect(submitButton.disabled).toBe(false);

    formElement.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    await Promise.resolve();

    const patchReq = httpMock.expectOne('http://localhost:8080/matches/m-201');
    expect(patchReq.request.method).toBe('PATCH');
    expect(patchReq.request.body).toEqual({ slots: 14 });
    patchReq.flush({ ...sampleMatch, slots: 14 });
    await fixture.whenStable();

    expect(updatedMatches).toHaveLength(1);
    expect(updatedMatches[0].slots).toBe(14);
    expect(root.querySelector('dialog')?.open).toBe(false);
  });

  it('highlights only the failing field when date is changed to past and allows editing location of overdue match', async () => {
    const overdueMatch: Match = {
      ...sampleMatch,
      id: 'm-overdue',
      scheduledAt: '2026-11-25T20:00:00',
    };

    const fixture = TestBed.createComponent(EditMatchDialog);
    fixture.componentRef.setInput('match', overdueMatch);
    await fixture.whenStable();

    fixture.componentInstance.openDialog();
    await fixture.whenStable();

    const root = fixture.nativeElement as HTMLElement;
    const dateInput = root.querySelector<HTMLInputElement>('#edit-match-date')!;
    const timeInput = root.querySelector<HTMLInputElement>('#edit-match-time')!;
    const locationInput = root.querySelector<HTMLInputElement>('#edit-match-location')!;
    const submitButton = root.querySelector<HTMLButtonElement>('button[type="submit"]')!;

    setInputValue(locationInput, 'Arena Central');
    await fixture.whenStable();

    expect(dateInput.getAttribute('aria-invalid')).toBe('false');
    expect(timeInput.getAttribute('aria-invalid')).toBe('false');
    expect(submitButton.disabled).toBe(false);

    setInputValue(dateInput, '2026-11-24');
    await fixture.whenStable();

    expect(dateInput.getAttribute('aria-invalid')).toBe('true');
    expect(timeInput.getAttribute('aria-invalid')).toBe('false');
    expect(root.textContent).toContain('Escolha uma data no futuro.');
    expect(submitButton.disabled).toBe(true);
  });
});
