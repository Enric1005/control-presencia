import { sessionWith } from '../testing/sessions';
import { hasExpired } from './session';

describe('Session', () => {
  it('expires exactly at its time', () => {
    const session = sessionWith({ expiresAt: '2026-12-15T10:00:00Z' });

    expect(hasExpired(session, Date.parse('2026-12-15T09:59:59Z'))).toBe(false);
    expect(hasExpired(session, Date.parse('2026-12-15T10:00:00Z'))).toBe(true);
  });
});
