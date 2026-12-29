import { summaryOf } from './schedule-summary';

describe('summaryOf', () => {
  function lettersOf(days: readonly { letter: string; kind: string }[], kind: string): string {
    return days
      .filter((day) => day.kind === kind)
      .map((day) => day.letter)
      .join('');
  }

  it('summarizes a continuous schedule', () => {
    const summary = summaryOf({
      type: 'CONTINUOUS',
      workingDays: ['FRIDAY', 'MONDAY'],
      slot: { start: '08:00', end: '15:00' },
      worksOnHolidays: false,
    });

    expect(summary.type).toBe('Corrido');
    expect(summary.hours).toBe('8:00 a 15:00');
    expect(lettersOf(summary.days, 'working')).toBe('LV');
  });

  it('summarizes a split schedule that ends at midnight', () => {
    const summary = summaryOf({
      type: 'SPLIT',
      workingDays: ['SUNDAY'],
      slots: [
        { start: '12:00', end: '16:00' },
        { start: '20:00', end: '00:00' },
      ],
      worksOnHolidays: true,
    });

    expect(summary.type).toBe('Partido');
    expect(summary.hours).toBe('12:00 a 16:00 y 20:00 a 0:00');
  });

  it('summarizes a rotating schedule by its shifts', () => {
    const summary = summaryOf({
      type: 'ROTATING',
      cycle: [
        { start: '07:00', end: '15:00' },
        { start: '15:00', end: '23:00' },
        { start: '23:00', end: '07:00' },
        null,
      ],
      worksOnHolidays: true,
    });

    expect(summary.type).toBe('Turnos rotatorios');
    expect(summary.days.map((day) => day.kind)).toEqual(['morning', 'evening', 'night', 'free']);
    expect(summary.hours).toBe('Ciclo de 4 días: 7:00 a 15:00, 15:00 a 23:00, 23:00 a 7:00');
  });
});
