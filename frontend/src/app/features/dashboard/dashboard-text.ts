export function getGreetingByHour(hour: number): string {
  if (hour >= 5 && hour < 12) {
    return 'Bom dia';
  }
  if (hour >= 12 && hour < 18) {
    return 'Boa tarde';
  }
  return 'Boa noite';
}

function formatPluralUnit(count: number, singularUnit: string, pluralUnit: string): string {
  return `${count} ${count === 1 ? singularUnit : pluralUnit}`;
}

/** "Em 2 dias e 4 horas", "Em 3 horas e 20 minutos", "Em 15 minutos". */
export function formatTimeUntilMatch(matchDate: Date, currentDate: Date): string {
  const minutesTotal = Math.floor((matchDate.getTime() - currentDate.getTime()) / 60_000);
  if (minutesTotal <= 0) {
    return 'Horário da partida já chegou';
  }

  const days = Math.floor(minutesTotal / (24 * 60));
  const hours = Math.floor((minutesTotal % (24 * 60)) / 60);
  const minutes = minutesTotal % 60;

  if (days > 0) {
    return hours > 0
      ? `Em ${formatPluralUnit(days, 'dia', 'dias')} e ${formatPluralUnit(hours, 'hora', 'horas')}`
      : `Em ${formatPluralUnit(days, 'dia', 'dias')}`;
  }
  if (hours > 0) {
    return minutes > 0
      ? `Em ${formatPluralUnit(hours, 'hora', 'horas')} e ${formatPluralUnit(minutes, 'minuto', 'minutos')}`
      : `Em ${formatPluralUnit(hours, 'hora', 'horas')}`;
  }
  return `Em ${formatPluralUnit(minutes, 'minuto', 'minutos')}`;
}
