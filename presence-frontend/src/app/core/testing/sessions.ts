import { Session } from '../domain/session';

const session: Session = {
  token: 'token-1',
  accountId: 'account-1',
  employeeId: 'employee-1',
  role: 'EMPLOYEE',
  expiresAt: '2100-01-01T00:00:00Z',
};

export function sessionWith(changes: Partial<Session>): Session {
  return { ...session, ...changes };
}
