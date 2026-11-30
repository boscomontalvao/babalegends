import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Icon } from 'app/shared/icon/icon';
import { PlayerCard as PlayerCardData } from 'app/shared/player-card/card.model';
import { PlayerCard } from 'app/shared/player-card/player-card';

@Component({
  selector: 'app-auth-shell',
  imports: [RouterLink, Icon, PlayerCard],
  templateUrl: './auth-shell.html',
  styleUrl: './auth-shell.css'
})
export class AuthShell {
  public readonly activeTab = input.required<'login' | 'register'>();
  public readonly pageHeading = input.required<string>();
  public readonly returnUrl = input<string>();

  protected readonly showcaseCard: PlayerCardData = {
    userId: 'showcase',
    name: 'Jogador Exemplo',
    pictureUrl: null,
    overall: 80,
    pace: 88,
    dribbling: 84,
    shooting: 82,
    defending: 66,
    passing: 76,
    physicality: 84,
    calibrated: true,
  };

  protected readonly authQueryParams = computed(() => {
    const targetUrl = this.returnUrl();
    return targetUrl ? { returnUrl: targetUrl } : null;
  });
}
