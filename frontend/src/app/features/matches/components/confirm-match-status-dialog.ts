import { Component, computed, ElementRef, inject, output, signal, viewChild } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { toApiError } from 'app/core/http/api-error';
import { Icon } from 'app/shared/icon/icon';
import { Match } from 'app/features/matches/data-access/match.model';
import { MatchesApi } from 'app/features/matches/data-access/matches.api';

export type MatchStatusAction = 'complete' | 'cancel';

@Component({
  selector: 'app-confirm-match-status-dialog',
  imports: [Icon],
  templateUrl: './confirm-match-status-dialog.html',
})
export class ConfirmMatchStatusDialog {
  public readonly matchUpdated = output<Match>();

  private readonly matchesApi = inject(MatchesApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  private readonly targetMatchId = signal<string | null>(null);
  protected readonly statusAction = signal<MatchStatusAction>('complete');
  protected readonly isSubmitting = signal(false);
  protected readonly serverErrorMessage = signal('');

  protected readonly dialogTitle = computed(() =>
    this.statusAction() === 'complete' ? 'Concluir partida?' : 'Cancelar partida?',
  );

  protected readonly dialogDescription = computed(() =>
    this.statusAction() === 'complete'
      ? 'A votação abre por 48h e os jogadores confirmados poderão avaliar uns aos outros. Essa ação não pode ser desfeita.'
      : 'Os jogadores não poderão mais responder à presença. Essa ação não pode ser desfeita.',
  );

  protected readonly confirmButtonLabel = computed(() => {
    if (this.statusAction() === 'complete') {
      return this.isSubmitting() ? 'Concluindo…' : 'Concluir partida';
    }
    return this.isSubmitting() ? 'Cancelando…' : 'Cancelar partida';
  });

  public openDialog(matchId: string, action: MatchStatusAction): void {
    this.targetMatchId.set(matchId);
    this.statusAction.set(action);
    this.isSubmitting.set(false);
    this.serverErrorMessage.set('');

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

  protected async confirmStatusChange(): Promise<void> {
    const matchId = this.targetMatchId();
    if (!matchId || this.isSubmitting()) {
      return;
    }

    this.isSubmitting.set(true);
    this.serverErrorMessage.set('');
    try {
      const request$ =
        this.statusAction() === 'complete'
          ? this.matchesApi.completeMatch(matchId)
          : this.matchesApi.cancelMatch(matchId);
      const updatedMatch = await firstValueFrom(request$);
      this.hideDialogElement();
      this.matchUpdated.emit(updatedMatch);
    } catch (error) {
      this.serverErrorMessage.set(toApiError(error).message);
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
