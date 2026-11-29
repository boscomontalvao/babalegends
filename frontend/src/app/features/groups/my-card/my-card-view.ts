import { CardTier, PlayerCard } from 'app/features/groups/data-access/card.model';

export interface CardAttributeRow {
  label: string;
  shortLabel: string;
  value: number;
  barWidthPercent: number;
}

export const OVERALL_BADGE_CLASSES: Record<Exclude<CardTier, 'LEGENDARY'>, string> = {
  BRONZE:
    'flex items-center justify-center rounded-xl border border-bronze/30 bg-bronze/10 px-4.25 py-1.75',
  SILVER: 'flex items-center justify-center rounded-xl bg-surface-high px-4 py-1.5',
  GOLD: 'flex items-center justify-center rounded-xl border border-gold-card-light/30 bg-gold-card-light/10 px-4.25 py-1.75 shadow-2xs',
};

export const OVERALL_VALUE_CLASSES: Record<Exclude<CardTier, 'LEGENDARY'>, string> = {
  BRONZE: 'font-display text-title leading-7 font-bold text-bronze tabular-nums',
  SILVER: 'font-display text-title leading-7 font-bold text-silver tabular-nums',
  GOLD: 'font-display text-title leading-7 font-bold text-gold-card-light tabular-nums',
};

function buildCardAttributeRow(
  label: string,
  shortLabel: string,
  value: number,
): CardAttributeRow {
  return {
    label,
    shortLabel,
    value,
    barWidthPercent: Math.min(100, Math.max(0, value)),
  };
}

export function buildCardAttributeRows(card: PlayerCard): CardAttributeRow[] {
  return [
    buildCardAttributeRow('Ritmo', 'RIT', card.pace),
    buildCardAttributeRow('Chute', 'CHU', card.shooting),
    buildCardAttributeRow('Passe', 'PAS', card.passing),
    buildCardAttributeRow('Drible', 'DRI', card.dribbling),
    buildCardAttributeRow('Defesa', 'DEF', card.defending),
    buildCardAttributeRow('Físico', 'FIS', card.physicality),
  ];
}
