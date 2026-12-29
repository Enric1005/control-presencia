const millisInDay = 24 * 60 * 60 * 1000;

export function localDateOf(instant: string | number, zone: string): string {
  return wallClockOf(new Date(instant).getTime(), zone).slice(0, 10);
}

export function localTimeOf(instant: string | number, zone: string): string {
  return wallClockOf(new Date(instant).getTime(), zone).slice(11, 16);
}

export function instantOf(date: string, time: string, zone: string): string {
  const wallClock = Date.parse(`${date}T${time}:00Z`);
  const withOffsetBefore = wallClock - offsetAt(wallClock - millisInDay, zone);
  const withOffsetAfter = wallClock - offsetAt(wallClock + millisInDay, zone);
  const instant = [withOffsetBefore, withOffsetAfter].find((candidate) =>
    showsAs(candidate, wallClock, zone),
  );
  return new Date(instant ?? withOffsetBefore).toISOString();
}

export function plusDays(date: string, days: number): string {
  return new Date(Date.parse(date) + days * millisInDay).toISOString().slice(0, 10);
}

export function yearOf(date: string): number {
  return Number(date.slice(0, 4));
}

export function longDate(date: string): string {
  return formatted(date, { day: 'numeric', month: 'long', year: 'numeric' });
}

export function shortDate(date: string): string {
  return formatted(date, { day: 'numeric', month: 'short', year: 'numeric' });
}

export function weekdayDate(date: string): string {
  return formatted(date, { weekday: 'long', day: 'numeric', month: 'long' });
}

export function shortTime(time: string): string {
  return time.replace(/^0(\d)/, '$1');
}

function formatted(date: string, options: Intl.DateTimeFormatOptions): string {
  return new Intl.DateTimeFormat('es-ES', { ...options, timeZone: 'UTC' }).format(Date.parse(date));
}

function showsAs(instant: number, wallClock: number, zone: string): boolean {
  return instant + offsetAt(instant, zone) === wallClock;
}

function offsetAt(instant: number, zone: string): number {
  return Date.parse(`${wallClockOf(instant, zone).replace(' ', 'T')}Z`) - instant;
}

function wallClockOf(instant: number, zone: string): string {
  return new Intl.DateTimeFormat('sv-SE', {
    timeZone: zone,
    dateStyle: 'short',
    timeStyle: 'medium',
  }).format(instant);
}
