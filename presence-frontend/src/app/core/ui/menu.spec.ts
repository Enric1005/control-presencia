import { Session } from '../domain/session';
import { sessionWith } from '../testing/sessions';
import { menuFor } from './menu';

describe('menuFor', () => {
  function labelsFor(changes: Partial<Session>): string[] {
    return menuFor(sessionWith(changes)).map((item) => item.label);
  }

  it('shows each person only what they can use', () => {
    expect(labelsFor({})).toEqual(['Fichar']);
    expect(labelsFor({ role: 'MANAGER', employeeId: null })).toEqual([
      'Centros',
      'Empleados',
      'Horarios',
    ]);
    expect(labelsFor({ role: 'MANAGER' })).toEqual(['Fichar', 'Centros', 'Empleados', 'Horarios']);
  });
});
