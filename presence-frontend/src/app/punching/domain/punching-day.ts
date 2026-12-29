import { localDateOf } from '../../core/domain/calendar';
import { Punch, PunchType, PunchingRecord, Workday, WorkdaySlot } from './punch';

const entryMargin = 60 * 60 * 1000;

export class PunchingDay {
  readonly today: string;
  readonly workday: Workday;
  readonly punches: readonly Punch[];
  readonly isInside: boolean;

  constructor(
    record: PunchingRecord,
    readonly now: number,
  ) {
    this.today = localDateOf(now, record.zone);
    this.isInside = openWorkdayDate(record.punches) !== null;
    this.workday = currentWorkday(record, this.today, now);
    this.punches = record.punches
      .filter((punch) => this.shows(punch, record.zone))
      .toSorted((one, other) => Date.parse(one.at) - Date.parse(other.at));
  }

  get nextType(): PunchType {
    return this.isInside ? 'OUT' : 'IN';
  }

  get lastPunch(): Punch | null {
    return this.punches.at(-1) ?? null;
  }

  private shows(punch: Punch, zone: string): boolean {
    return punch.workdayDate === this.workday.date || localDateOf(punch.at, zone) === this.today;
  }
}

function currentWorkday(record: PunchingRecord, today: string, now: number): Workday {
  const date = openWorkdayDate(record.punches) ?? admittingDate(record.workdays, now) ?? today;
  return record.workdays.find((workday) => workday.date === date) ?? { date, slots: [] };
}

function openWorkdayDate(punches: readonly Punch[]): string | null {
  const dates = punches.map((punch) => punch.workdayDate);
  return dates.find((date) => count(punches, date, 'IN') > count(punches, date, 'OUT')) ?? null;
}

function count(punches: readonly Punch[], date: string, type: PunchType): number {
  return punches.filter((punch) => punch.workdayDate === date && punch.type === type).length;
}

function admittingDate(workdays: readonly Workday[], now: number): string | null {
  const admitting = workdays
    .flatMap((workday) => workday.slots.map((slot) => ({ date: workday.date, slot })))
    .filter(({ slot }) => admitsEntry(slot, now))
    .toSorted((one, other) => distance(one.slot, now) - distance(other.slot, now));
  return admitting[0]?.date ?? null;
}

function admitsEntry(slot: WorkdaySlot, now: number): boolean {
  return now >= Date.parse(slot.startsAt) - entryMargin && now < Date.parse(slot.endsAt);
}

function distance(slot: WorkdaySlot, now: number): number {
  return Math.abs(Date.parse(slot.startsAt) - now);
}
