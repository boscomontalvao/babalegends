export interface PlayerCard {
  userId: string;
  name: string;
  pictureUrl: string | null;
  overall: number;
  pace: number;
  shooting: number;
  passing: number;
  dribbling: number;
  defending: number;
  physicality: number;
  calibrated: boolean | null;
}

export type CardTier = 'BRONZE' | 'SILVER' | 'GOLD' | 'LEGENDARY';

export const CARD_TIER_LABELS: Record<CardTier, string> = {
  BRONZE: 'BRONZE',
  SILVER: 'PRATA',
  GOLD: 'OURO',
  LEGENDARY: 'LENDÁRIA',
};
