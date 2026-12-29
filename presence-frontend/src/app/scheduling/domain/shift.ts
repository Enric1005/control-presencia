import { TimeSlot, hoursText } from './schedule';

export type ShiftKind = 'morning' | 'evening' | 'night' | 'free';

export interface Shift {
  readonly kind: ShiftKind;
  readonly name: string;
  readonly hours: string;
}

const firstEveningHour = '12:00';
const firstNightHour = '20:00';
const firstMorningHour = '05:00';

const names: Record<ShiftKind, string> = {
  morning: 'Mañana',
  evening: 'Tarde',
  night: 'Noche',
  free: 'Libre',
};

export function shiftOf(slot: TimeSlot | null): Shift {
  const kind = slot === null ? 'free' : kindAt(slot.start);
  return { kind, name: names[kind], hours: slot === null ? 'Día libre' : hoursText([slot]) };
}

function kindAt(start: string): ShiftKind {
  if (start < firstMorningHour || start >= firstNightHour) return 'night';
  return start < firstEveningHour ? 'morning' : 'evening';
}
