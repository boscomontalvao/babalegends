const LOCAL_DATE_TIME_PATTERN = /^(\d{4})-(\d{2})-(\d{2})[T ](\d{2}):(\d{2})(?::(\d{2}))?/;

const WEEKDAY_FORMATTER = new Intl.DateTimeFormat('pt-BR', { weekday: 'long' });
const ABBREVIATED_WEEKDAY_FORMATTER = new Intl.DateTimeFormat('pt-BR', { weekday: 'short' });
const SHORT_MONTH_FORMATTER = new Intl.DateTimeFormat('pt-BR', { month: 'short' });
const DAY_FORMATTER = new Intl.DateTimeFormat('pt-BR', { day: '2-digit' });
const TIME_FORMATTER = new Intl.DateTimeFormat('pt-BR', {
  hour: '2-digit',
  minute: '2-digit',
  hour12: false,
});

function capitalizeText(text: string): string {
  return text.charAt(0).toUpperCase() + text.slice(1);
}

/**
 * Reads an API local date-time (`scheduledAt`, e.g. `2026-11-17T21:30:00`). It has no time zone,
 * so it must not be converted: the numbers are used as they are.
 */
export function parseLocalDateTime(value: string): Date {
  const parsedDateTime = LOCAL_DATE_TIME_PATTERN.exec(value);
  if (!parsedDateTime) {
    throw new Error(`Invalid local date-time: ${value}`);
  }
  const [, year, month, day, hour, minute, second] = parsedDateTime;
  return new Date(+year, +month - 1, +day, +hour, +minute, second ? +second : 0);
}

/** "Quinta-feira" */
export function formatWeekDayName(date: Date): string {
  return capitalizeText(WEEKDAY_FORMATTER.format(date));
}

/** "Quinta" */
export function formatShortWeekdayName(date: Date): string {
  return capitalizeText(WEEKDAY_FORMATTER.format(date).split('-')[0]);
}

/** "Qui" */
export function formatAbbreviatedWeekdayName(date: Date): string {
  return capitalizeText(ABBREVIATED_WEEKDAY_FORMATTER.format(date).replace('.', ''));
}

/** "17 Out" */
export function formatDayAndMonth(date: Date): string {
  return `${DAY_FORMATTER.format(date)} ${capitalizeText(SHORT_MONTH_FORMATTER.format(date).replace('.', ''))}`;
}

/** "20:00" */
export function formatTimeOfDay(date: Date): string {
  return TIME_FORMATTER.format(date);
}

function getWeekSundayMidnightMs(date: Date): number {
  return new Date(date.getFullYear(), date.getMonth(), date.getDate() - date.getDay()).getTime();
}

/** `true` when both dates fall in the same Sunday-to-Saturday calendar week. */
export function isSameCalendarWeek(firstDate: Date, secondDate: Date): boolean {
  return getWeekSundayMidnightMs(firstDate) === getWeekSundayMidnightMs(secondDate);
}

function padTwoDigits(value: number): string {
  return String(value).padStart(2, '0');
}

/** Local calendar date formatted as `YYYY-MM-DD` (never converted to UTC). */
export function formatLocalDateIso(date: Date): string {
  return `${date.getFullYear()}-${padTwoDigits(date.getMonth() + 1)}-${padTwoDigits(date.getDate())}`;
}

/** Splits an API `scheduledAt` string into `YYYY-MM-DD` and `HH:mm` for date/time inputs. */
export function extractDateAndTimeInputs(value: string): { date: string; time: string } {
  const parsedDate = parseLocalDateTime(value);
  return {
    date: formatLocalDateIso(parsedDate),
    time: `${padTwoDigits(parsedDate.getHours())}:${padTwoDigits(parsedDate.getMinutes())}`,
  };
}
