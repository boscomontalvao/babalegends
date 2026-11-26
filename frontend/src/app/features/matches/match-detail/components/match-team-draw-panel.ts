import { Component, computed, input, linkedSignal, output } from '@angular/core';

import { Icon } from '../../../../shared/icon/icon';
import { parseLocalDateTime } from '../../../../shared/utils/local-date-time';
import {
  calculateMaxTeamCount,
  canDrawTeams,
  MIN_PLAYERS_PER_TEAM,
  MIN_TEAMS,
} from '../../data-access/team.model';

@Component({
  selector: 'app-match-team-draw-panel',
  imports: [Icon],
  templateUrl: './match-team-draw-panel.html',
  host: {
    class: 'flex flex-col gap-4 rounded-xl bg-surface-raised p-4 shadow-md',
  },
})
export class MatchTeamDrawPanel {
  private readonly DEFAULT_SEGMENT_MAX_TEAMS = 4;

  public readonly confirmedCount = input.required<number>();
  public readonly scheduledAt = input.required<string>();
  public readonly currentDate = input.required<Date>();
  public readonly hasDrawnTeams = input(false);
  public readonly isDrawing = input(false);
  public readonly errorMessage = input('');

  public readonly drawRequested = output<number>();

  protected readonly maxTeamCount = computed(() => calculateMaxTeamCount(this.confirmedCount()));
  protected readonly isPastMatchTime = computed(
    () => parseLocalDateTime(this.scheduledAt()).getTime() <= this.currentDate().getTime(),
  );
  protected readonly hasEnoughConfirmed = computed(() => canDrawTeams(this.confirmedCount()));
  protected readonly isDrawAvailable = computed(
    () => !this.isPastMatchTime() && this.hasEnoughConfirmed(),
  );

  protected readonly segmentedOptions = computed(() => {
    const highestOption = Math.max(this.DEFAULT_SEGMENT_MAX_TEAMS, this.maxTeamCount());
    return Array.from(
      { length: highestOption - MIN_TEAMS + 1 },
      (_, index) => MIN_TEAMS + index,
    );
  });

  protected readonly selectedTeamCount = linkedSignal<number, number>({
    source: () => this.maxTeamCount(),
    computation: (maxTeams, previous) => {
      const currentSelection = previous?.value ?? MIN_TEAMS;
      if (maxTeams < MIN_TEAMS) {
        return MIN_TEAMS;
      }
      return Math.min(currentSelection, maxTeams);
    },
  });

  protected readonly teamRulesSummary = computed(() => {
    const confirmed = this.confirmedCount();
    const maxTeams = this.maxTeamCount();
    if (!this.hasEnoughConfirmed()) {
      return `Mínimo de ${MIN_PLAYERS_PER_TEAM} confirmados por time: 10 para 2 times, 15 para 3 e 20 para 4.`;
    }
    if (maxTeams === MIN_TEAMS) {
      return `Mínimo de ${MIN_PLAYERS_PER_TEAM} confirmados por time. Com ${confirmed} confirmados, só dá para 2 times.`;
    }
    return `Mínimo de ${MIN_PLAYERS_PER_TEAM} confirmados por time. Com ${confirmed} confirmados, dá para até ${maxTeams} times.`;
  });

  protected readonly drawUnavailableReason = computed(() => {
    if (this.isPastMatchTime()) {
      return 'O horário de início da partida já passou.';
    }
    if (!this.hasEnoughConfirmed()) {
      const confirmed = this.confirmedCount();
      const minimumRequired = MIN_TEAMS * MIN_PLAYERS_PER_TEAM;
      const todayLabel = confirmed === 1 ? 'Hoje é 1.' : `Hoje são ${confirmed}.`;
      return `Precisa de pelo menos ${minimumRequired} confirmados. ${todayLabel}`;
    }
    return undefined;
  });

  protected readonly drawButtonLabel = computed(() => {
    if (this.isDrawing()) {
      return 'Sorteando…';
    }
    if (this.isDrawAvailable() && this.hasDrawnTeams()) {
      return 'Sortear de novo';
    }
    return 'Sortear times';
  });

  protected readonly drawDisclaimerText = computed(() => {
    if (this.isPastMatchTime()) {
      return 'O sorteio só pode ser feito antes do início da partida.';
    }
    if (!this.hasEnoughConfirmed()) {
      return 'Aguardando confirmação dos demais jogadores para liberar o sorteio.';
    }
    if (this.hasDrawnTeams()) {
      return 'Sortear de novo substitui os times atuais. Se alguém mudar a presença, os times são apagados.';
    }
    return 'Times ainda não sorteados. Se alguém mudar a presença depois do sorteio, os times são apagados.';
  });

  protected isTeamOptionDisabled(optionCount: number): boolean {
    if (this.isPastMatchTime() || this.isDrawing()) {
      return true;
    }
    if (!this.hasEnoughConfirmed()) {
      return optionCount > MIN_TEAMS;
    }
    return optionCount > this.maxTeamCount();
  }

  protected selectTeamCount(optionCount: number): void {
    if (!this.isTeamOptionDisabled(optionCount)) {
      this.selectedTeamCount.set(optionCount);
    }
  }

  protected requestDraw(): void {
    if (this.isDrawAvailable() && !this.isDrawing()) {
      this.drawRequested.emit(this.selectedTeamCount());
    }
  }
}
