import { localTimeOf } from '../../core/domain/calendar';
import { Punch } from './punch';
import { PunchingDay } from './punching-day';

const millisInHour = 60 * 60 * 1000;

export interface Bar {
  readonly left: number;
  readonly width: number;
  readonly label: string;
}

export interface Mark {
  readonly left: number;
  readonly label: string;
}

export interface Timeline {
  readonly hours: readonly Mark[];
  readonly expected: readonly Bar[];
  readonly worked: readonly Bar[];
  readonly now: number | null;
}

interface Span {
  readonly from: number;
  readonly to: number;
}

export function timelineOf(day: PunchingDay, zone: string): Timeline | null {
  const expected = day.workday.slots.map((slot) => spanOf(slot.startsAt, slot.endsAt));
  if (expected.length === 0) return null;
  const worked = workedSpans(day);
  const axis = axisAround([...expected, ...worked]);
  return {
    hours: hoursOf(axis, zone),
    expected: expected.map((span) => barOf(span, axis, zone)),
    worked: worked.map((span) => barOf(span, axis, zone)),
    now: day.now >= axis.from && day.now <= axis.to ? positionOf(day.now, axis) : null,
  };
}

function workedSpans(day: PunchingDay): Span[] {
  const punches = day.punches.filter((punch) => punch.workdayDate === day.workday.date);
  return punches.flatMap((punch, index) =>
    punch.type === 'IN' ? [spanOf(punch.at, exitAfter(punches, index, day.now))] : [],
  );
}

function exitAfter(punches: readonly Punch[], index: number, now: number): string | number {
  const next = punches[index + 1];
  return next?.type === 'OUT' ? next.at : now;
}

function spanOf(from: string | number, to: string | number): Span {
  return { from: new Date(from).getTime(), to: new Date(to).getTime() };
}

function axisAround(spans: readonly Span[]): Span {
  const from = Math.min(...spans.map((span) => span.from));
  const to = Math.max(...spans.map((span) => span.to));
  return {
    from: Math.floor(from / millisInHour - 0.5) * millisInHour,
    to: Math.ceil(to / millisInHour + 0.5) * millisInHour,
  };
}

function hoursOf(axis: Span, zone: string): Mark[] {
  const count = (axis.to - axis.from) / millisInHour;
  const step = count > 14 ? 3 : 1;
  const hours = Array.from(
    { length: count - 1 },
    (_, index) => axis.from + (index + 1) * millisInHour,
  );
  return hours
    .filter((_, index) => index % step === 0)
    .map((hour) => ({
      left: positionOf(hour, axis),
      label: String(Number(localTimeOf(hour, zone).slice(0, 2))),
    }));
}

function barOf(span: Span, axis: Span, zone: string): Bar {
  const left = positionOf(span.from, axis);
  return {
    left,
    width: positionOf(span.to, axis) - left,
    label: `${localTimeOf(span.from, zone)} a ${localTimeOf(span.to, zone)}`,
  };
}

function positionOf(instant: number, axis: Span): number {
  return ((instant - axis.from) / (axis.to - axis.from)) * 100;
}
