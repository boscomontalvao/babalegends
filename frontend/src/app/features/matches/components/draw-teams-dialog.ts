import { Component, computed, ElementRef, inject, input, signal, viewChild } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { toApiError } from '../../../core/http/api-error';
import { MatchesApi } from '../data-access/matches.api';
import { calculateMaxTeamCount, MIN_TEAMS, Team } from '../data-access/team.model';

/**
 * Asks how many teams to form, draws them (`POST /matches/{id}/teams/draw`) and shows the result.
 * Drawing again replaces the previous teams. Open it with `openDialog()`.
 */
@Component({
  selector: 'app-draw-teams-dialog',
  templateUrl: './draw-teams-dialog.html',
})
export class DrawTeamsDialog {
  public readonly matchId = input.required<string>();
  public readonly confirmedCount = input.required<number>();

  private readonly matchesApi = inject(MatchesApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  protected readonly teamCountOptions = computed(() =>
    Array.from(
      { length: Math.max(0, calculateMaxTeamCount(this.confirmedCount()) - MIN_TEAMS + 1) },
      (_, index) => MIN_TEAMS + index,
    ),
  );
  protected readonly teamCount = signal(MIN_TEAMS);
  protected readonly drawnTeams = signal<Team[]>([]);
  protected readonly isDrawingTeams = signal(false);
  protected readonly errorMessage = signal('');

  public openDialog(): void {
    this.teamCount.set(MIN_TEAMS);
    this.drawnTeams.set([]);
    this.errorMessage.set('');
    this.dialogElement().nativeElement.showModal();
  }

  protected closeDialog(): void {
    this.dialogElement().nativeElement.close();
  }

  protected updateTeamCount(event: Event): void {
    this.teamCount.set(Number((event.target as HTMLSelectElement).value));
  }

  protected async drawTeams(): Promise<void> {
    this.isDrawingTeams.set(true);
    this.errorMessage.set('');
    try {
      this.drawnTeams.set(
        await firstValueFrom(this.matchesApi.drawTeams(this.matchId(), this.teamCount())),
      );
    } catch (error) {
      this.errorMessage.set(toApiError(error).message);
    } finally {
      this.isDrawingTeams.set(false);
    }
  }
}
