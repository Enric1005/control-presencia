import { plusDays, shortDate } from '../../core/domain/calendar';

export interface Employee {
  readonly id: string;
  readonly code: string;
  readonly name: string;
  readonly centerId: string;
  readonly active: boolean;
}

export interface EmployeeDraft {
  readonly name: string;
  readonly centerId: string;
  readonly email: string;
  readonly password: string;
}

export interface Team {
  readonly id: string;
  readonly name: string;
}

export interface TeamMembership {
  readonly employeeId: string;
  readonly teamId: string;
  readonly from: string;
  readonly to?: string;
}

export interface StaffMember {
  readonly employee: Employee;
  readonly center: string;
  readonly team: string | null;
  readonly nextChange: string | null;
  readonly today: string;
}

export function teamIdOn(memberships: readonly TeamMembership[], date: string): string | null {
  return memberships.find((membership) => isActiveOn(membership, date))?.teamId ?? null;
}

export function nextChangeAfter(
  memberships: readonly TeamMembership[],
  teams: readonly Team[],
  today: string,
): string | null {
  const next = memberships.find((membership) => membership.from > today);
  if (next) return `${teamName(teams, next.teamId)} desde el ${shortDate(next.from)}`;
  const lastDay = memberships.find((membership) => isActiveOn(membership, today))?.to;
  return lastDay ? `Sin equipo desde el ${shortDate(plusDays(lastDay, 1))}` : null;
}

export function teamName(teams: readonly Team[], id: string | null): string | null {
  return teams.find((team) => team.id === id)?.name ?? null;
}

function isActiveOn(membership: TeamMembership, date: string): boolean {
  return membership.from <= date && (membership.to === undefined || membership.to >= date);
}
