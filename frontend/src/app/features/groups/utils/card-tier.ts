import { CardTier } from 'app/features/groups/data-access/card.model';

export function resolveCardTier(overall: number): CardTier {
  if (overall <= 59) {
    return 'BRONZE';
  }
  if (overall <= 75) {
    return 'SILVER';
  }
  if (overall <= 85) {
    return 'GOLD';
  }
  return 'LEGENDARY';
}
