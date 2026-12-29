import { shortTime } from '../../core/domain/calendar';

export interface TimeSlot {
  readonly start: string;
  readonly end: string;
}

export interface ContinuousSchedule {
  readonly type: 'CONTINUOUS';
  readonly workingDays: readonly string[];
  readonly slot: TimeSlot;
  readonly worksOnHolidays: boolean;
}

export interface SplitSchedule {
  readonly type: 'SPLIT';
  readonly workingDays: readonly string[];
  readonly slots: readonly TimeSlot[];
  readonly worksOnHolidays: boolean;
}

export interface RotatingSchedule {
  readonly type: 'ROTATING';
  readonly cycle: readonly (TimeSlot | null)[];
  readonly worksOnHolidays: boolean;
}

export type Schedule = ContinuousSchedule | SplitSchedule | RotatingSchedule;
export type ScheduleType = Schedule['type'];

export interface SavedSchedule {
  readonly id: string;
  readonly name: string;
  readonly schedule: Schedule;
}

export const weekdays = [
  { id: 'MONDAY', letter: 'L', name: 'Lunes' },
  { id: 'TUESDAY', letter: 'M', name: 'Martes' },
  { id: 'WEDNESDAY', letter: 'X', name: 'Miércoles' },
  { id: 'THURSDAY', letter: 'J', name: 'Jueves' },
  { id: 'FRIDAY', letter: 'V', name: 'Viernes' },
  { id: 'SATURDAY', letter: 'S', name: 'Sábado' },
  { id: 'SUNDAY', letter: 'D', name: 'Domingo' },
];

export function hoursText(slots: readonly TimeSlot[]): string {
  return slots.map((slot) => `${shortTime(slot.start)} a ${shortTime(slot.end)}`).join(' y ');
}
