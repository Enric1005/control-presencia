import { Punch } from './punch';
import { PunchingDay } from './punching-day';
import { timelineOf } from './timeline';

const zone = 'Atlantic/Canary';

function entryAt(at: string): Punch {
  return { id: at, workdayDate: '2026-12-29', type: 'IN', at, origin: 'WEB' };
}

function dayWith(slots: [string, string][], punches: Punch[], now: string): PunchingDay {
  const workday = {
    date: '2026-12-29',
    slots: slots.map(([startsAt, endsAt]) => ({ startsAt, endsAt })),
  };
  return new PunchingDay({ zone, workdays: [workday], punches }, Date.parse(now));
}

describe('timelineOf', () => {
  it('places the workday, the worked hours and the current time', () => {
    const day = dayWith(
      [['2026-12-29T08:00:00Z', '2026-12-29T16:00:00Z']],
      [entryAt('2026-12-29T08:00:00Z')],
      '2026-12-29T12:00:00Z',
    );

    const timeline = timelineOf(day, zone)!;

    expect(timeline.hours.map((hour) => hour.label)).toEqual([
      '8',
      '9',
      '10',
      '11',
      '12',
      '13',
      '14',
      '15',
      '16',
    ]);
    expect(timeline.expected).toEqual([{ left: 10, width: 80, label: '08:00 a 16:00' }]);
    expect(timeline.worked).toEqual([{ left: 10, width: 40, label: '08:00 a 12:00' }]);
    expect(timeline.now).toBe(50);
  });

  it('hides the current time when it is far from the workday', () => {
    const day = dayWith(
      [['2026-12-29T15:00:00Z', '2026-12-29T18:00:00Z']],
      [],
      '2026-12-29T09:00:00Z',
    );

    expect(timelineOf(day, zone)?.now).toBeNull();
  });

  it('has nothing to draw without a workday', () => {
    expect(timelineOf(dayWith([], [], '2026-12-29T09:00:00Z'), zone)).toBeNull();
  });
});
