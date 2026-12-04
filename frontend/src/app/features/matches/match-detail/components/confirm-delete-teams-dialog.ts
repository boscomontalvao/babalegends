import { Component, computed, ElementRef, inject, output, signal, viewChild } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { toApiError } from 'app/core/http/api-error';
import { Icon } from 'app/shared/icon/icon';
import { MatchesApi } from 'app/features/matches/data-access/matches.api';

@Component({
  selector: 'app-confirm-delete-teams-dialog',
  imports: [Icon],
  templateUrl: './confirm-delete-teams-dialog.html',
})
export class ConfirmDeleteTeamsDialog {
  public readonly teamsDeleted = output<void>();
  public readonly deleteConflict = output<void>();

  private readonly matchesApi = inject(MatchesApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  private readonly targetMatchId = signal<string | null>(null);
  protected readonly isSubmitting = signal(false);
  protected readonly serverErrorMessage = signal('');

  protected readonly confirmButtonLabel = computed(() =>
    this.isSubmitting() ? 'Apagando…' : 'Apagar times',
  );

  public openDialog(matchId: string): void {
    this.targetMatchId.set(matchId);
    this.isSubmitting.set(false);
    this.serverErrorMessage.set('');

    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.showModal === 'function') {
      dialog.showModal();
    } else {
      dialog.setAttribute('open', '');
    }
  }

  protected async confirmDeleteTeams(): Promise<void> {
    const matchId = this.targetMatchId();
    if (!matchId || this.isSubmitting()) {
      return;
    }

    this.isSubmitting.set(true);
    this.serverErrorMessage.set('');
    try {
      await firstValueFrom(this.matchesApi.deleteTeams(matchId));
      this.hideDialogElement();
      this.teamsDeleted.emit();
    } catch (error) {
      const apiError = toApiError(error);
      this.serverErrorMessage.set(apiError.message);
      if (apiError.status === 409) {
        this.deleteConflict.emit();
      }
    } finally {
      this.isSubmitting.set(false);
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

  private hideDialogElement(): void {
    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.close === 'function') {
      dialog.close();
    } else {
      dialog.removeAttribute('open');
    }
  }
}
