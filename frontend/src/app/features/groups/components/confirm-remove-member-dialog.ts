import { Component, computed, ElementRef, inject, output, signal, viewChild } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { ApiError, toApiError } from 'app/core/http/api-error';
import { Icon } from 'app/shared/icon/icon';
import { Member } from 'app/features/groups/data-access/group.model';
import { GroupsApi } from 'app/features/groups/data-access/groups.api';

export type RemoveMemberDialogMode = 'remove' | 'leave';

@Component({
  selector: 'app-confirm-remove-member-dialog',
  imports: [Icon],
  templateUrl: './confirm-remove-member-dialog.html',
})
export class ConfirmRemoveMemberDialog {
  public readonly memberRemoved = output<{ userId: string; mode: RemoveMemberDialogMode }>();
  public readonly removeFailed = output<ApiError>();

  private readonly groupsApi = inject(GroupsApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  private readonly targetGroupId = signal<string | null>(null);
  private readonly targetUserId = signal<string | null>(null);
  protected readonly targetMemberName = signal('');
  protected readonly dialogMode = signal<RemoveMemberDialogMode>('remove');
  protected readonly isSubmitting = signal(false);

  protected readonly dialogTitle = computed(() =>
    this.dialogMode() === 'remove'
      ? `Remover ${this.targetMemberName()} do grupo?`
      : 'Sair do grupo?',
  );

  protected readonly dialogDescription = computed(() =>
    this.dialogMode() === 'remove'
      ? 'Ele sai das partidas agendadas e perde o acesso ao grupo. O histórico dele fica.'
      : 'Você sai das partidas agendadas e perde o acesso ao grupo. Seu histórico fica.',
  );

  protected readonly confirmButtonLabel = computed(() => {
    if (this.dialogMode() === 'remove') {
      return this.isSubmitting() ? 'Removendo…' : 'Remover';
    }
    return this.isSubmitting() ? 'Saindo…' : 'Sair do grupo';
  });

  public openDialog(groupId: string, member: Member, mode: RemoveMemberDialogMode): void {
    this.targetGroupId.set(groupId);
    this.targetUserId.set(member.userId);
    this.targetMemberName.set(member.name);
    this.dialogMode.set(mode);
    this.isSubmitting.set(false);

    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.showModal === 'function') {
      dialog.showModal();
    } else {
      dialog.setAttribute('open', '');
    }
  }

  protected closeDialog(): void {
    if (this.isSubmitting()) {
      return;
    }
    this.hideDialogElement();
  }

  protected handleDialogCancel(event: Event): void {
    if (this.isSubmitting()) {
      event.preventDefault();
    }
  }

  protected async confirmRemoval(): Promise<void> {
    const groupId = this.targetGroupId();
    const userId = this.targetUserId();
    const mode = this.dialogMode();
    if (!groupId || !userId || this.isSubmitting()) {
      return;
    }

    this.isSubmitting.set(true);
    try {
      await firstValueFrom(this.groupsApi.removeGroupMember(groupId, userId));
      this.hideDialogElement();
      this.memberRemoved.emit({ userId, mode });
    } catch (error) {
      this.hideDialogElement();
      this.removeFailed.emit(toApiError(error));
    } finally {
      this.isSubmitting.set(false);
    }
  }

  private hideDialogElement(): void {
    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.close === 'function') {
      dialog.close();
    } else {
      dialog.removeAttribute('open');
    }
  }
}
