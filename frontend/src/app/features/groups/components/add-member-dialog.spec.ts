import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { apiUrlInterceptor } from '../../../core/http/api-url.interceptor';
import { errorInterceptor } from '../../../core/http/error.interceptor';
import { Member } from '../data-access/group.model';
import { AddMemberDialog } from './add-member-dialog';

describe('AddMemberDialog', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AddMemberDialog],
      providers: [
        provideHttpClient(withInterceptors([apiUrlInterceptor, errorInterceptor])),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  function setInputValue(input: HTMLInputElement, value: string): void {
    input.value = value;
    input.dispatchEvent(new Event('input', { bubbles: true }));
    input.dispatchEvent(new Event('blur', { bubbles: true }));
  }

  it('shows the exact 404 and 409 error messages from the design and emits memberAdded on success', async () => {
    const fixture = TestBed.createComponent(AddMemberDialog);
    fixture.componentRef.setInput('groupId', 'g-101');
    const addedMembers: Member[] = [];
    fixture.componentInstance.memberAdded.subscribe((member) => addedMembers.push(member));
    await fixture.whenStable();

    fixture.componentInstance.openDialog();
    await fixture.whenStable();

    const root = fixture.nativeElement as HTMLElement;
    const emailInput = root.querySelector<HTMLInputElement>('#add-member-email')!;
    const submitButton = root.querySelector<HTMLButtonElement>('button[type="submit"]')!;
    const formElement = root.querySelector<HTMLFormElement>('form')!;

    expect(submitButton.disabled).toBe(true);

    setInputValue(emailInput, 'email-invalido');
    await fixture.whenStable();
    expect(submitButton.disabled).toBe(true);

    setInputValue(emailInput, 'inexistente@example.com');
    await fixture.whenStable();
    expect(submitButton.disabled).toBe(false);

    formElement.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    await Promise.resolve();

    httpMock
      .expectOne('http://localhost:8080/groups/g-101/members')
      .flush({ detail: 'User not found' }, { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();

    expect(root.textContent).toContain('Nenhum jogador encontrado com este e-mail.');

    setInputValue(emailInput, 'ana@example.com');
    await fixture.whenStable();
    expect(root.textContent).not.toContain('Nenhum jogador encontrado com este e-mail.');

    formElement.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    await Promise.resolve();

    httpMock
      .expectOne('http://localhost:8080/groups/g-101/members')
      .flush(
        { detail: 'User is already a member of this group.' },
        { status: 409, statusText: 'Conflict' },
      );
    await fixture.whenStable();

    expect(root.textContent).toContain('Este jogador já faz parte do grupo.');

    setInputValue(emailInput, 'novo@example.com');
    await fixture.whenStable();

    formElement.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    await Promise.resolve();

    const successReq = httpMock.expectOne('http://localhost:8080/groups/g-101/members');
    expect(successReq.request.body).toEqual({ email: 'novo@example.com' });
    successReq.flush({
      userId: 'u-new',
      name: 'Novo Jogador',
      picture: null,
      role: 'MEMBER',
    });
    await fixture.whenStable();

    expect(addedMembers).toHaveLength(1);
    expect(addedMembers[0].name).toBe('Novo Jogador');
    expect(root.querySelector('dialog')?.open).toBe(false);
  });
});
