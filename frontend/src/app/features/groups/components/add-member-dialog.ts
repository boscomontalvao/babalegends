import {
  Component,
  computed,
  ElementRef,
  inject,
  input,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { form, FormField, submit, validate } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';

import { toApiError } from 'app/core/http/api-error';
import { Icon } from 'app/shared/icon/icon';
import { Member } from 'app/features/groups/data-access/group.model';
import { GroupsApi } from 'app/features/groups/data-access/groups.api';

@Component({
  selector: 'app-add-member-dialog',
  imports: [FormField, Icon],
  templateUrl: './add-member-dialog.html',
})
export class AddMemberDialog {
  private readonly EMAIL_MAX_LENGTH = 150;
  private readonly EMAIL_PATTERN = /^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\.)+[A-Za-z]{2,}$/;

  public readonly groupId = input.required<string>();
  public readonly memberAdded = output<Member>();

  private readonly groupsApi = inject(GroupsApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  protected readonly memberFormModel = signal({ email: '' });
  protected readonly memberForm = form(this.memberFormModel, (path) => {
    validate(path.email, ({ value }) => {
      const trimmedEmail = value().trim();
      if (trimmedEmail.length === 0) {
        return { kind: 'required', message: 'Informe o e-mail do jogador.' };
      }
      if (trimmedEmail.length > this.EMAIL_MAX_LENGTH) {
        return {
          kind: 'maxLength',
          message: `O e-mail deve ter no máximo ${this.EMAIL_MAX_LENGTH} caracteres.`,
        };
      }
      if (!this.EMAIL_PATTERN.test(trimmedEmail)) {
        return { kind: 'email', message: 'Informe um e-mail válido.' };
      }
      return undefined;
    });
  });
  protected readonly serverErrorMessage = signal('');

  protected readonly displayedErrorMessage = computed(() => {
    const serverMessage = this.serverErrorMessage();
    if (serverMessage) {
      return serverMessage;
    }
    const emailField = this.memberForm.email();
    const hasInteracted = emailField.touched() || emailField.dirty();
    if (hasInteracted && emailField.invalid()) {
      return emailField.errors().at(0)?.message ?? '';
    }
    return '';
  });

  public openDialog(): void {
    this.memberFormModel.set({ email: '' });
    this.memberForm().reset();
    this.serverErrorMessage.set('');
    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.showModal === 'function') {
      dialog.showModal();
    } else {
      dialog.setAttribute('open', '');
    }
  }

  protected closeDialog(): void {
    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.close === 'function') {
      dialog.close();
    } else {
      dialog.removeAttribute('open');
    }
  }

  protected clearServerError(): void {
    if (this.serverErrorMessage()) {
      this.serverErrorMessage.set('');
    }
  }

  protected async submitAddMember(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.memberForm, async () => {
      this.serverErrorMessage.set('');
      try {
        const addedMember = await firstValueFrom(
          this.groupsApi.addGroupMember(this.groupId(), {
            email: this.memberFormModel().email.trim(),
          }),
        );
        this.closeDialog();
        this.memberAdded.emit(addedMember);
      } catch (error) {
        const apiError = toApiError(error);
        if (apiError.status === 404) {
          this.serverErrorMessage.set('Nenhum jogador encontrado com este e-mail.');
        } else if (apiError.status === 409) {
          this.serverErrorMessage.set('Este jogador já faz parte do grupo.');
        } else if (apiError.status === 400 && apiError.fieldErrors['email']) {
          this.serverErrorMessage.set('Informe um e-mail válido.');
        } else {
          this.serverErrorMessage.set(apiError.message);
        }
      }
    });
  }
}
