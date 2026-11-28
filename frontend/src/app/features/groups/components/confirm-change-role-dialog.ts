import { Component, computed, ElementRef, inject, output, signal, viewChild } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { ApiError, toApiError } from 'app/core/http/api-error';
import { Icon } from 'app/shared/icon/icon';
import { GroupRole, Member } from 'app/features/groups/data-access/group.model';
import { GroupsApi } from 'app/features/groups/data-access/groups.api';

@Component({
  selector: 'app-confirm-change-role-dialog',
  imports: [Icon],
  templateUrl: './confirm-change-role-dialog.html',
})
export class ConfirmChangeRoleDialog {
  public readonly roleChanged = output<Member>();
  public readonly roleChangeFailed = output<ApiError>();

  private readonly groupsApi = inject(GroupsApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  private readonly targetGroupId = signal<string | null>(null);
  private readonly targetUserId = signal<string | null>(null);
  protected readonly targetMemberName = signal('');
  protected readonly targetNextRole = signal<GroupRole>('ADMIN');
  protected readonly isTargetCurrentUser = signal(false);
  protected readonly isSubmitting = signal(false);

  protected readonly isPromotingToAdmin = computed(() => this.targetNextRole() === 'ADMIN');

  protected readonly dialogTitle = computed(() => {
    if (this.isPromotingToAdmin()) {
      return `Tornar ${this.targetMemberName()} admin?`;
    }
    return this.isTargetCurrentUser()
      ? 'Deixar de ser admin?'
      : `Remover admin de ${this.targetMemberName()}?`;
  });

  protected readonly dialogDescription = computed(() => {
    if (this.isPromotingToAdmin()) {
      return 'Ele poderá adicionar e remover membros, editar configurações do grupo, gerenciar partidas e sortear times.';
    }
    return this.isTargetCurrentUser()
      ? 'Você passa a ser Membro e perde as permissões de administração do grupo.'
      : 'Ele passa a ser Membro e perde as permissões de administração do grupo.';
  });

  protected readonly confirmButtonLabel = computed(() => {
    if (this.isPromotingToAdmin()) {
      return this.isSubmitting() ? 'Salvando…' : 'Tornar admin';
    }
    if (this.isTargetCurrentUser()) {
      return this.isSubmitting() ? 'Salvando…' : 'Deixar de ser admin';
    }
    return this.isSubmitting() ? 'Removendo…' : 'Remover admin';
  });

  public openDialog(
    groupId: string,
    member: Member,
    nextRole: GroupRole,
    isCurrentUser: boolean,
  ): void {
    this.targetGroupId.set(groupId);
    this.targetUserId.set(member.userId);
    this.targetMemberName.set(member.name);
    this.targetNextRole.set(nextRole);
    this.isTargetCurrentUser.set(isCurrentUser);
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

  protected async confirmRoleChange(): Promise<void> {
    const groupId = this.targetGroupId();
    const userId = this.targetUserId();
    const nextRole = this.targetNextRole();
    if (!groupId || !userId || this.isSubmitting()) {
      return;
    }

    this.isSubmitting.set(true);
    try {
      const updatedMember = await firstValueFrom(
        this.groupsApi.changeGroupMemberRole(groupId, userId, { role: nextRole }),
      );
      this.hideDialogElement();
      this.roleChanged.emit(updatedMember);
    } catch (error) {
      this.hideDialogElement();
      this.roleChangeFailed.emit(toApiError(error));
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
