import { Component, computed, DestroyRef, inject, signal, viewChild } from '@angular/core';
import { Router } from '@angular/router';

import { CurrentUserStore } from 'app/core/auth/current-user.store';
import { ApiError } from 'app/core/http/api-error';
import { Avatar } from 'app/shared/avatar/avatar';
import { Icon } from 'app/shared/icon/icon';
import { AddMemberDialog } from 'app/features/groups/components/add-member-dialog';
import { ConfirmChangeRoleDialog } from 'app/features/groups/components/confirm-change-role-dialog';
import {
  ConfirmRemoveMemberDialog,
  RemoveMemberDialogMode,
} from 'app/features/groups/components/confirm-remove-member-dialog';
import { MemberCardDrawer } from 'app/features/groups/components/member-card-drawer';
import { CurrentGroup } from 'app/features/groups/data-access/current-group';
import { GROUP_ROLE_LABELS, GroupRole, Member } from 'app/features/groups/data-access/group.model';
import { GroupsStore } from 'app/features/groups/data-access/groups.store';
import { CardTier, PlayerCard as PlayerCardData } from 'app/shared/player-card/card.model';
import { resolveCardTier } from 'app/shared/player-card/card-tier';

interface MemberRowViewModel {
  member: Member;
  userId: string;
  name: string;
  picture: string | null;
  overall: number;
  overallBadgeClasses: string;
  isCalibrated: boolean;
  role: GroupRole;
  roleLabel: string;
  isAdminRole: boolean;
  isCurrentUser: boolean;
  canEditCard: boolean;
  canChangeRole: boolean;
  roleActionLabel: string;
  nextRole: GroupRole;
  canRemoveOrLeave: boolean;
  removeActionLabel: string;
  removeDialogMode: RemoveMemberDialogMode;
  hasActions: boolean;
}

@Component({
  selector: 'app-members-list',
  imports: [
    AddMemberDialog,
    Avatar,
    ConfirmChangeRoleDialog,
    ConfirmRemoveMemberDialog,
    Icon,
    MemberCardDrawer,
  ],
  templateUrl: './members-list.html',
  host: {
    '(document:click)': 'handleDocumentClick($event)',
    '(document:keydown.escape)': 'closeActionsMenu()',
  },
})
export class MembersList {
  private readonly TOAST_DURATION_MS = 6_000;
  private readonly DEFAULT_OVERALL = 50;
  private readonly GERAL_BADGE_CLASSES: Record<CardTier, string> = {
    BRONZE:
      'inline-flex items-center justify-center rounded-lg border border-bronze/30 bg-surface px-2.75 py-0.75 font-display text-sm leading-5 font-bold tracking-wide text-bronze tabular-nums',
    SILVER:
      'inline-flex items-center justify-center rounded-lg border border-silver/30 bg-surface px-2.75 py-0.75 font-display text-sm leading-5 font-bold tracking-wide text-silver tabular-nums',
    GOLD: 'inline-flex items-center justify-center rounded-lg border border-gold-card-light/30 bg-surface px-2.75 py-0.75 font-display text-sm leading-5 font-bold tracking-wide text-gold-card-light tabular-nums',
    LEGENDARY:
      'inline-flex items-center justify-center rounded-lg border border-legendary-cyan/40 bg-legendary-purple/15 px-2.75 py-0.75 font-display text-sm leading-5 font-bold tracking-wide text-legendary-cyan tabular-nums',
  };

  private readonly currentGroup = inject(CurrentGroup);
  private readonly groupsStore = inject(GroupsStore);
  private readonly currentUserStore = inject(CurrentUserStore);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  private readonly addMemberDialog = viewChild(AddMemberDialog);
  private readonly confirmChangeRoleDialog = viewChild(ConfirmChangeRoleDialog);
  private readonly confirmRemoveMemberDialog = viewChild(ConfirmRemoveMemberDialog);
  private readonly memberCardDrawer = viewChild(MemberCardDrawer);

  private toastTimerId: ReturnType<typeof setTimeout> | null = null;

  protected readonly group = this.currentGroup.group;
  protected readonly isAdmin = this.currentGroup.isAdmin;
  protected readonly isLoading = this.currentGroup.isMembersLoading;
  protected readonly loadError = this.currentGroup.membersError;

  protected readonly openMenuUserId = signal<string | null>(null);
  protected readonly errorToastMessage = signal<string | null>(null);

  protected readonly memberRows = computed<MemberRowViewModel[]>(() => {
    const members = this.currentGroup.members();
    const currentUserId = this.currentUserStore.user()?.id;
    const isAdminUser = this.isAdmin();

    return [...members]
      .sort((firstMember, secondMember) => {
        if (firstMember.role !== secondMember.role) {
          return firstMember.role === 'ADMIN' ? -1 : 1;
        }
        const overallDifference =
          (secondMember.overall ?? this.DEFAULT_OVERALL) -
          (firstMember.overall ?? this.DEFAULT_OVERALL);
        if (overallDifference !== 0) {
          return overallDifference;
        }
        const nameComparison = firstMember.name.localeCompare(secondMember.name, 'pt-BR');
        if (nameComparison !== 0) {
          return nameComparison;
        }
        return firstMember.userId.localeCompare(secondMember.userId);
      })
      .map((member) => {
        const isCurrentUser = currentUserId === member.userId;
        const isAdminRole = member.role === 'ADMIN';
        const overall = member.overall ?? this.DEFAULT_OVERALL;
        const cardTier = resolveCardTier(overall);
        const canChangeRole = isAdminUser;
        const canRemoveOrLeave = isAdminUser || isCurrentUser;

        return {
          member,
          userId: member.userId,
          name: member.name,
          picture: member.picture,
          overall,
          overallBadgeClasses: this.GERAL_BADGE_CLASSES[cardTier],
          isCalibrated: member.calibrated !== false,
          role: member.role,
          roleLabel: GROUP_ROLE_LABELS[member.role],
          isAdminRole,
          isCurrentUser,
          canEditCard: isAdminUser,
          canChangeRole,
          roleActionLabel: isAdminRole ? 'Remover admin' : 'Tornar admin',
          nextRole: isAdminRole ? 'MEMBER' : 'ADMIN',
          canRemoveOrLeave,
          removeActionLabel: isCurrentUser ? 'Sair do grupo' : 'Remover do grupo',
          removeDialogMode: isCurrentUser ? 'leave' : 'remove',
          hasActions: true,
        };
      });
  });

  protected readonly footerSummaryLabel = computed(() => {
    const memberCount = this.memberRows().length;
    return memberCount === 1
      ? 'Mostrando 1 membro'
      : `Mostrando ${memberCount} membros`;
  });

  public constructor() {
    this.destroyRef.onDestroy(() => {
      if (this.toastTimerId !== null) {
        clearTimeout(this.toastTimerId);
      }
    });
  }

  protected reloadMembers(): void {
    this.currentGroup.reloadGroupMembers();
  }

  protected toggleActionsMenu(userId: string, event: Event): void {
    event.stopPropagation();
    this.openMenuUserId.update((currentUserId) =>
      currentUserId === userId ? null : userId,
    );
  }

  protected closeActionsMenu(): void {
    this.openMenuUserId.set(null);
  }

  protected handleDocumentClick(event: Event): void {
    const clickedTarget = event.target;
    if (
      this.openMenuUserId() !== null &&
      clickedTarget instanceof Element &&
      !clickedTarget.closest('[data-member-actions-menu]')
    ) {
      this.closeActionsMenu();
    }
  }

  protected openAddMemberDialog(): void {
    this.closeActionsMenu();
    this.addMemberDialog()?.openDialog();
  }

  protected openViewMemberCardDrawer(member: Member): void {
    this.closeActionsMenu();
    this.memberCardDrawer()?.openViewDrawer(member);
  }

  protected openEditMemberCardDrawer(member: Member): void {
    this.closeActionsMenu();
    this.memberCardDrawer()?.openEditDrawer(member);
  }

  protected handleMemberCardSaved(updatedCard: PlayerCardData): void {
    this.currentGroup.updateGroupMemberCardSummary(
      updatedCard.userId,
      updatedCard.overall,
      updatedCard.calibrated ?? true,
    );
  }

  protected handleMemberAdded(addedMember: Member): void {
    this.currentGroup.upsertGroupMember(addedMember);
  }

  protected openChangeRoleDialog(
    member: Member,
    nextRole: GroupRole,
    isCurrentUser: boolean,
  ): void {
    const activeGroupId = this.group()?.id;
    if (!activeGroupId) {
      return;
    }

    this.closeActionsMenu();
    this.confirmChangeRoleDialog()?.openDialog(activeGroupId, member, nextRole, isCurrentUser);
  }

  protected handleMemberRoleChanged(updatedMember: Member): void {
    const activeGroupId = this.group()?.id;
    this.currentGroup.upsertGroupMember(updatedMember);
    if (activeGroupId && updatedMember.userId === this.currentUserStore.user()?.id) {
      this.groupsStore.updateGroupRole(activeGroupId, updatedMember.role);
    }
  }

  protected openRemoveOrLeaveDialog(member: Member, mode: RemoveMemberDialogMode): void {
    const activeGroupId = this.group()?.id;
    if (!activeGroupId) {
      return;
    }

    this.closeActionsMenu();
    this.confirmRemoveMemberDialog()?.openDialog(activeGroupId, member, mode);
  }

  protected handleMemberRemoved(event: { userId: string; mode: RemoveMemberDialogMode }): void {
    const activeGroupId = this.group()?.id;
    if (!activeGroupId) {
      return;
    }

    if (event.mode === 'leave') {
      this.groupsStore.removeGroup(activeGroupId);
      void this.router.navigate(['/'], { replaceUrl: true });
      return;
    }

    this.currentGroup.removeGroupMemberLocally(event.userId);
  }

  protected handleMemberActionError(apiError: ApiError): void {
    if (apiError.status === 400) {
      this.showErrorToast('O grupo precisa ter pelo menos um admin.\nPromova outro admin primeiro.');
      return;
    }

    if (apiError.status === 403) {
      this.groupsStore.reloadGroups();
      this.currentGroup.reloadGroupMembers();
      this.showErrorToast(apiError.message);
      return;
    }

    if (apiError.status === 404) {
      this.groupsStore.reloadGroups();
      this.currentGroup.reloadGroupMembers();
      return;
    }

    this.showErrorToast(apiError.message);
  }

  protected dismissErrorToast(): void {
    if (this.toastTimerId !== null) {
      clearTimeout(this.toastTimerId);
      this.toastTimerId = null;
    }
    this.errorToastMessage.set(null);
  }

  private showErrorToast(message: string): void {
    if (this.toastTimerId !== null) {
      clearTimeout(this.toastTimerId);
    }
    this.errorToastMessage.set(message);
    this.toastTimerId = setTimeout(() => {
      this.errorToastMessage.set(null);
      this.toastTimerId = null;
    }, this.TOAST_DURATION_MS);
  }
}
