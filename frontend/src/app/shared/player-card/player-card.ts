import { Component, computed, input } from '@angular/core';

import {
  CARD_TIER_LABELS,
  CardTier,
  PlayerCard as PlayerCardData,
} from 'app/shared/player-card/card.model';
import { resolveCardTier } from 'app/shared/player-card/card-tier';

interface CardTierVisualConfig {
  tierClass: string;
  label: string;
  frameAsset: string;
  shieldAsset: string;
  silhouetteAsset: string;
  ratingClasses: string;
  tierBadgeClasses: string;
  compactTierBadgeClasses: string;
  crestTextClasses: string;
  nameClasses: string;
}

interface CardStatCell {
  label: string;
  value: number;
}

@Component({
  selector: 'app-player-card',
  templateUrl: './player-card.html',
  styleUrl: './player-card.css',
})
export class PlayerCard {
  private readonly TIER_VISUALS: Record<CardTier, CardTierVisualConfig> = {
    BRONZE: {
      tierClass: 'card-tier-bronze',
      label: CARD_TIER_LABELS.BRONZE,
      frameAsset: 'cards/frame-bronze.svg',
      shieldAsset: 'cards/shield-bronze.svg',
      silhouetteAsset: 'cards/silhouette-bronze.svg',
      ratingClasses: 'text-bronze',
      tierBadgeClasses:
        'inline-flex items-center rounded-full border border-bronze/30 bg-bronze/15 px-2.25 py-0.75 font-display text-base leading-6 font-semibold tracking-[0.1em] text-bronze uppercase',
      compactTierBadgeClasses:
        'inline-flex items-center rounded-full border border-bronze/30 bg-bronze/15 px-2 py-0.5 font-display text-[10px] leading-[15px] font-bold tracking-[0.1em] text-bronze uppercase',
      crestTextClasses: 'text-bronze',
      nameClasses: 'text-text',
    },
    SILVER: {
      tierClass: 'card-tier-silver',
      label: CARD_TIER_LABELS.SILVER,
      frameAsset: 'cards/frame-silver.svg',
      shieldAsset: 'cards/shield-silver.svg',
      silhouetteAsset: 'cards/silhouette-silver.svg',
      ratingClasses: 'text-silver',
      tierBadgeClasses:
        'inline-flex items-center rounded-full bg-silver/15 px-2 py-0.5 font-display text-base leading-6 font-semibold tracking-[0.1em] text-silver uppercase',
      compactTierBadgeClasses:
        'inline-flex items-center rounded-full bg-silver/15 px-2 py-0.5 font-display text-[10px] leading-[15px] font-bold tracking-[0.1em] text-silver uppercase',
      crestTextClasses: 'text-silver',
      nameClasses: 'text-text',
    },
    GOLD: {
      tierClass: 'card-tier-gold',
      label: CARD_TIER_LABELS.GOLD,
      frameAsset: 'cards/frame-gold.svg',
      shieldAsset: 'cards/shield-gold.svg',
      silhouetteAsset: 'cards/silhouette-gold.svg',
      ratingClasses: 'text-gold-card-light',
      tierBadgeClasses:
        'inline-flex items-center rounded-full border border-gold-card-light/30 bg-gold-card-light/15 px-2.25 py-0.75 font-display text-base leading-6 font-semibold tracking-[0.1em] text-gold-card-light uppercase',
      compactTierBadgeClasses:
        'inline-flex items-center rounded-full border border-gold-card-light/30 bg-gold-card-light/15 px-2 py-0.5 font-display text-[10px] leading-[15px] font-bold tracking-[0.1em] text-gold-card-light uppercase',
      crestTextClasses: 'text-gold-card-light',
      nameClasses: 'text-text',
    },
    LEGENDARY: {
      tierClass: 'card-tier-legendary',
      label: CARD_TIER_LABELS.LEGENDARY,
      frameAsset: 'cards/frame-legendary.svg',
      shieldAsset: 'cards/shield-legendary.svg',
      silhouetteAsset: 'cards/silhouette-legendary.svg',
      ratingClasses: 'bg-clip-text text-transparent card-legendary-gradient-text',
      tierBadgeClasses:
        'inline-flex items-center rounded-full border border-legendary-cyan/40 bg-legendary-purple/20 px-2.25 py-0.75 font-display text-base leading-6 font-bold tracking-[0.1em] text-legendary-cyan uppercase card-legendary-pill-shadow',
      compactTierBadgeClasses:
        'inline-flex items-center rounded-full border border-legendary-cyan/40 bg-legendary-purple/20 px-2 py-0.5 font-display text-[10px] leading-[15px] font-bold tracking-[0.1em] text-legendary-cyan uppercase card-legendary-pill-shadow',
      crestTextClasses: 'bg-clip-text text-transparent card-legendary-gradient-text',
      nameClasses: 'bg-clip-text text-transparent card-legendary-name-text',
    },
  };

  public readonly card = input.required<PlayerCardData>();
  public readonly tier = input<CardTier>();
  public readonly maskAttributes = input(false);
  public readonly size = input<'default' | 'compact'>('default');

  protected readonly isCompact = computed(() => this.size() === 'compact');

  protected readonly resolvedTier = computed<CardTier>(
    () => this.tier() ?? resolveCardTier(this.card().overall),
  );

  protected readonly tierVisuals = computed<CardTierVisualConfig>(
    () => this.TIER_VISUALS[this.resolvedTier()],
  );

  protected readonly resolvedTierBadgeClasses = computed<string>(() =>
    this.isCompact()
      ? this.tierVisuals().compactTierBadgeClasses
      : this.tierVisuals().tierBadgeClasses,
  );

  protected readonly statCells = computed<CardStatCell[]>(() => {
    const currentCard = this.card();
    return [
      { label: 'RIT', value: currentCard.pace },
      { label: 'DRI', value: currentCard.dribbling },
      { label: 'CHU', value: currentCard.shooting },
      { label: 'DEF', value: currentCard.defending },
      { label: 'PAS', value: currentCard.passing },
      { label: 'FIS', value: currentCard.physicality },
    ];
  });
}
