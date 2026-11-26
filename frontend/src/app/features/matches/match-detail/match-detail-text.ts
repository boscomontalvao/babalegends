const DAY_MONTH_FORMATTER = new Intl.DateTimeFormat('pt-BR', {
  day: '2-digit',
  month: '2-digit',
});

const TIME_FORMATTER = new Intl.DateTimeFormat('pt-BR', {
  hour: '2-digit',
  minute: '2-digit',
  hour12: false,
});

export function formatRespondedAtInstant(respondedAt: string | null): string {
  if (!respondedAt) {
    return '-';
  }
  const instantDate = new Date(respondedAt);
  if (Number.isNaN(instantDate.getTime())) {
    return '-';
  }
  return `${DAY_MONTH_FORMATTER.format(instantDate)}, ${TIME_FORMATTER.format(instantDate)}`;
}

/**
 * Formats the remaining post-match voting window message from `votingClosesAt` (UTC instant),
 * or returns `undefined` when voting is closed or expired.
 */
export function formatVotingOpenBanner(
  isOpen: boolean,
  votingClosesAt: string | null,
  currentDate: Date,
): string | undefined {
  if (!isOpen || !votingClosesAt) {
    return undefined;
  }
  const closesAtMs = new Date(votingClosesAt).getTime();
  const remainingMs = closesAtMs - currentDate.getTime();
  if (Number.isNaN(closesAtMs) || remainingMs <= 0) {
    return undefined;
  }

  const remainingHours = Math.ceil(remainingMs / 3_600_000);
  if (remainingMs < 3_600_000) {
    const remainingMinutes = Math.max(1, Math.ceil(remainingMs / 60_000));
    return `Votação aberta por mais ${remainingMinutes}min. As notas são anônimas.`;
  }
  return `Votação aberta por mais ${remainingHours}h. As notas são anônimas.`;
}
