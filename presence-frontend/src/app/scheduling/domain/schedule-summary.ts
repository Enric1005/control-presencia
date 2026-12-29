import {
  ContinuousSchedule,
  RotatingSchedule,
  Schedule,
  ScheduleType,
  SplitSchedule,
  hoursText,
  weekdays,
} from './schedule';
import { shiftOf } from './shift';

export interface DayMark {
  readonly letter: string;
  readonly name: string;
  readonly kind: string;
}

export interface ScheduleSummary {
  readonly type: string;
  readonly days: readonly DayMark[];
  readonly hours: string;
}

type Summaries = {
  [Type in ScheduleType]: (schedule: Extract<Schedule, { type: Type }>) => ScheduleSummary;
};

const summaries: Summaries = {
  CONTINUOUS: (schedule: ContinuousSchedule) => ({
    type: 'Corrido',
    days: weekOf(schedule.workingDays),
    hours: hoursText([schedule.slot]),
  }),
  SPLIT: (schedule: SplitSchedule) => ({
    type: 'Partido',
    days: weekOf(schedule.workingDays),
    hours: hoursText(schedule.slots),
  }),
  ROTATING: (schedule: RotatingSchedule) => ({
    type: 'Turnos rotatorios',
    days: schedule.cycle.map((slot) => markOf(shiftOf(slot))),
    hours: cycleText(schedule),
  }),
};

export function summaryOf(schedule: Schedule): ScheduleSummary {
  const summarize = summaries[schedule.type] as (schedule: Schedule) => ScheduleSummary;
  return summarize(schedule);
}

function weekOf(workingDays: readonly string[]): DayMark[] {
  return weekdays.map(({ id, letter, name }) => ({
    letter,
    name,
    kind: workingDays.includes(id) ? 'working' : 'free',
  }));
}

function markOf({ name, hours, kind }: ReturnType<typeof shiftOf>): DayMark {
  return { letter: name.charAt(0), name: `${name}: ${hours}`, kind };
}

function cycleText(schedule: RotatingSchedule): string {
  const hours = schedule.cycle.filter((slot) => slot !== null).map((slot) => hoursText([slot]));
  return `Ciclo de ${schedule.cycle.length} días: ${[...new Set(hours)].join(', ')}`;
}
