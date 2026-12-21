export interface Session {
  readonly token: string;
  readonly accountId: string;
  readonly employeeId: string | null;
  readonly expiresAt: string;
}

export interface Credentials {
  readonly email: string;
  readonly password: string;
}

export function hasExpired(session: Session, now: number): boolean {
  return Date.parse(session.expiresAt) <= now;
}
