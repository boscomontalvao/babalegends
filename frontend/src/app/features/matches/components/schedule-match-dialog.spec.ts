import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { apiUrlInterceptor } from '../../../core/http/api-url.interceptor';
import { errorInterceptor } from '../../../core/http/error.interceptor';
import { Match } from '../data-access/match.model';
import { ScheduleMatchDialog } from './schedule-match-dialog';

describe('ScheduleMatchDialog', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date(2026, 10, 26, 12, 0, 0));

    await TestBed.configureTestingModule({
      imports: [ScheduleMatchDialog],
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

  it('disables submit until valid, highlights only the field that failed, allows typing slots, and omits auto-confirm banner', async () => {
    const fixture = TestBed.createComponent(ScheduleMatchDialog);
    fixture.componentRef.setInput('groupId', 'g-101');
    const scheduledMatches: Match[] = [];
    fixture.componentInstance.matchScheduled.subscribe((match) => scheduledMatches.push(match));
    await fixture.whenStable();

    fixture.componentInstance.openDialog();
    await fixture.whenStable();

    const root = fixture.nativeElement as HTMLElement;
    const formElement = root.querySelector<HTMLFormElement>('form')!;
    const submitButton = root.querySelector<HTMLButtonElement>('button[type="submit"]')!;
    const dateInput = root.querySelector<HTMLInputElement>('#schedule-match-date')!;
    const timeInput = root.querySelector<HTMLInputElement>('#schedule-match-time')!;
    const locationInput = root.querySelector<HTMLInputElement>('#schedule-match-location')!;
    const slotsInput = root.querySelector<HTMLInputElement>('#schedule-match-slots')!;

    expect(submitButton.disabled).toBe(true);
    expect(root.textContent).not.toContain('Você já fica confirmado');

    setInputValue(dateInput, '2026-11-30');
    timeInput.dispatchEvent(new Event('blur', { bubbles: true }));
    await fixture.whenStable();

    expect(dateInput.getAttribute('aria-invalid')).toBe('false');
    expect(timeInput.getAttribute('aria-invalid')).toBe('true');
    expect(root.textContent).toContain('Informe o horário da partida.');

    setInputValue(timeInput, '20:00');
    setInputValue(dateInput, '2026-11-20');
    await fixture.whenStable();

    expect(dateInput.getAttribute('aria-invalid')).toBe('true');
    expect(timeInput.getAttribute('aria-invalid')).toBe('false');
    expect(root.textContent).toContain('Escolha uma data no futuro.');

    setInputValue(dateInput, '2026-12-03');
    setInputValue(locationInput, 'Society Gol de Placa');
    setInputValue(slotsInput, '14');
    await fixture.whenStable();

    expect(submitButton.disabled).toBe(false);

    formElement.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    await Promise.resolve();

    const req = httpMock.expectOne('http://localhost:8080/groups/g-101/matches');
    expect(req.request.body).toEqual({
      scheduledAt: '2026-12-03T20:00:00',
      location: 'Society Gol de Placa',
      slots: 14,
    });
    req.flush({
      id: 'm-created',
      groupId: 'g-101',
      scheduledAt: '2026-12-03T20:00:00',
      location: 'Society Gol de Placa',
      slots: 14,
      status: 'SCHEDULED',
      confirmedCount: 0,
    });
    await fixture.whenStable();

    expect(scheduledMatches).toHaveLength(1);
    expect(scheduledMatches[0].slots).toBe(14);
    expect(root.querySelector('dialog')?.open).toBe(false);
  });
});
