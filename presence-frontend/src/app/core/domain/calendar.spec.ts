import { instantOf, localDateOf, localTimeOf, longDate, plusDays, shortTime } from './calendar';

const canary = 'Atlantic/Canary';

describe('calendar', () => {
  it('reads the date and the time of the center', () => {
    expect(localDateOf('2026-07-01T23:30:00Z', canary)).toBe('2026-07-02');
    expect(localTimeOf('2026-07-01T23:30:00Z', canary)).toBe('00:30');
    expect(localTimeOf('2026-07-01T23:30:00Z', 'Europe/Madrid')).toBe('01:30');
  });

  it('turns the time of the center into an instant in winter and in summer', () => {
    expect(instantOf('2026-12-29', '09:00', canary)).toBe('2026-12-29T09:00:00.000Z');
    expect(instantOf('2026-07-01', '09:00', canary)).toBe('2026-07-01T08:00:00.000Z');
  });

  it('moves forward a time that does not exist and takes the first of a repeated one', () => {
    expect(instantOf('2027-03-28', '01:30', canary)).toBe('2027-03-28T01:30:00.000Z');
    expect(instantOf('2026-10-25', '01:30', canary)).toBe('2026-10-25T00:30:00.000Z');
    expect(instantOf('2026-10-25', '02:00', canary)).toBe('2026-10-25T02:00:00.000Z');
  });

  it('adds days across months and years', () => {
    expect(plusDays('2026-12-31', 1)).toBe('2027-01-01');
    expect(plusDays('2027-03-01', -1)).toBe('2027-02-28');
  });

  it('writes dates and times as people do', () => {
    expect(longDate('2027-01-06')).toBe('6 de enero de 2027');
    expect(shortTime('08:05')).toBe('8:05');
    expect(shortTime('00:00')).toBe('0:00');
    expect(shortTime('15:00')).toBe('15:00');
  });
});
