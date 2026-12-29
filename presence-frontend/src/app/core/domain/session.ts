export type Role = 'EMPLOYEE' | 'MANAGER';

export interface Session {
  readonly token: string;
  readonly accountId: string;
  readonly employeeId: string | null;
  readonly role: Role;
  readonly expiresAt: string;
}

export interface Credentials {
  readonly email: string;
  readonly password: string;
}

export function hasExpired(session: Session, now: number): boolean {
  return Date.parse(session.expiresAt) <= now;
}

export function isManager(session: Session): boolean {
  return session.role === 'MANAGER';
}

export function canPunch(session: Session): boolean {
  return session.employeeId !== null;
}
