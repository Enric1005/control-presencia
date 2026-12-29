import { localTimeOf, shortDate, shortTime, weekdayDate } from '../../core/domain/calendar';
import { Punch } from '../domain/punch';
import { PunchingDay } from '../domain/punching-day';
import { timelineOf } from '../domain/timeline';

export function punchingViewOf(day: PunchingDay, zone: string) {
  return {
    day,
    date: weekdayDate(day.today),
    time: localTimeOf(day.now, zone),
    status: statusOf(day, zone),
    workday: workdayText(day, zone),
    action: day.isInside ? 'Fichar salida' : 'Fichar entrada',
    icon: day.isInside ? ('leave' as const) : ('enter' as const),
    timeline: timelineOf(day, zone),
    punches: day.punches.map((punch) => ({
      id: punch.id,
      label: labelOf(punch),
      time: localTimeOf(punch.at, zone),
    })),
  };
}

function statusOf(day: PunchingDay, zone: string): string {
  if (day.lastPunch === null) return 'Aún no has entrado';
  const place = day.isInside ? 'Dentro' : 'Fuera';
  return `${place} desde las ${localTimeOf(day.lastPunch.at, zone)}`;
}

function workdayText(day: PunchingDay, zone: string): string {
  if (day.workday.slots.length === 0) return 'Hoy no tienes jornada';
  const hours = day.workday.slots.map(
    (slot) =>
      `${shortTime(localTimeOf(slot.startsAt, zone))} a ${shortTime(localTimeOf(slot.endsAt, zone))}`,
  );
  const name = day.workday.date === day.today ? 'Hoy' : `Turno del ${shortDate(day.workday.date)}`;
  return `${name}: ${hours.join(' y ')}`;
}

function labelOf(punch: Punch): string {
  if (punch.origin === 'AUTOMATIC') return 'Salida automática';
  return punch.type === 'IN' ? 'Entrada' : 'Salida';
}
