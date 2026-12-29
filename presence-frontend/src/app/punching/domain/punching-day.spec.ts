import { Punch, PunchType, PunchingRecord, Workday } from './punch';
import { PunchingDay } from './punching-day';

const morning: Workday = {
  date: '2026-12-29',
  slots: [{ startsAt: '2026-12-29T08:00:00Z', endsAt: '2026-12-29T15:00:00Z' }],
};
const night: Workday = {
  date: '2026-12-28',
  slots: [{ startsAt: '2026-12-28T23:00:00Z', endsAt: '2026-12-29T07:00:00Z' }],
};

function punch(type: PunchType, at: string, workdayDate = '2026-12-29'): Punch {
  return { id: at, workdayDate, type, at, origin: 'WEB' };
}

function dayAt(now: string, changes: Partial<PunchingRecord>): PunchingDay {
  const record = { zone: 'Atlantic/Canary', workdays: [morning], punches: [], ...changes };
  return new PunchingDay(record, Date.parse(now));
}

describe('PunchingDay', () => {
  it('asks for the entry first and for the exit afterwards', () => {
    const entry = punch('IN', '2026-12-29T07:58:00Z');
    const exit = punch('OUT', '2026-12-29T15:01:00Z');

    expect(dayAt('2026-12-29T07:52:00Z', {}).nextType).toBe('IN');
    expect(dayAt('2026-12-29T09:00:00Z', { punches: [entry] }).nextType).toBe('OUT');
    expect(dayAt('2026-12-29T16:00:00Z', { punches: [entry, exit] }).nextType).toBe('IN');
  });

  it('keeps the night workday after midnight', () => {
    const entry = punch('IN', '2026-12-28T22:55:00Z', '2026-12-28');

    const day = dayAt('2026-12-29T02:00:00Z', { workdays: [night, morning], punches: [entry] });

    expect(day.workday).toEqual(night);
    expect(day.isInside).toBe(true);
    expect(day.punches).toEqual([entry]);
  });

  it('shows the workday that can be entered from exactly one hour before', () => {
    const early: Workday = {
      date: '2026-12-30',
      slots: [{ startsAt: '2026-12-30T00:30:00Z', endsAt: '2026-12-30T08:00:00Z' }],
    };

    expect(dayAt('2026-12-29T23:29:59Z', { workdays: [morning, early] }).workday).toEqual(morning);
    expect(dayAt('2026-12-29T23:30:00Z', { workdays: [morning, early] }).workday).toEqual(early);
  });

  it('still shows the exit just made at the end of the night', () => {
    const punches = [
      punch('OUT', '2026-12-29T07:02:00Z', '2026-12-28'),
      punch('IN', '2026-12-28T22:55:00Z', '2026-12-28'),
    ];

    const day = dayAt('2026-12-29T07:03:00Z', { workdays: [night], punches });

    expect(day.lastPunch?.type).toBe('OUT');
    expect(day.workday).toEqual({ date: '2026-12-29', slots: [] });
  });
});
