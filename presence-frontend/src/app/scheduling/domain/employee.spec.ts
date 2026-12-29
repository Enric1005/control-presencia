import { TeamMembership, nextChangeAfter, teamIdOn } from './employee';

describe('team of an employee', () => {
  const teams = [
    { id: 'mornings', name: 'Mañanas' },
    { id: 'evenings', name: 'Tardes' },
  ];
  const mornings = { employeeId: 'employee-1', teamId: 'mornings', from: '2026-12-01' };
  const evenings = { employeeId: 'employee-1', teamId: 'evenings', from: '2027-01-04' };

  it('changes exactly on the day of the change', () => {
    const memberships: TeamMembership[] = [{ ...mornings, to: '2027-01-03' }, evenings];

    expect(teamIdOn(memberships, '2026-11-30')).toBeNull();
    expect(teamIdOn(memberships, '2027-01-03')).toBe('mornings');
    expect(teamIdOn(memberships, '2027-01-04')).toBe('evenings');
  });

  it('announces the next change', () => {
    const ending = { ...mornings, to: '2027-01-03' };

    expect(nextChangeAfter([ending, evenings], teams, '2026-12-29')).toBe(
      'Tardes desde el 4 ene 2027',
    );
    expect(nextChangeAfter([ending], teams, '2026-12-29')).toBe('Sin equipo desde el 4 ene 2027');
    expect(nextChangeAfter([mornings], teams, '2026-12-29')).toBeNull();
  });
});
