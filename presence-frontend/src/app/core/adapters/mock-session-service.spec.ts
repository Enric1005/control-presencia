import { firstValueFrom } from 'rxjs';
import { hasExpired } from '../domain/session';
import {
  MockSessionService,
  mockCredentials,
  mockWrongCredentialsReason,
} from './mock-session-service';

describe('MockSessionService', () => {
  it('opens a session that has not expired and closes it', async () => {
    const service = new MockSessionService();

    const session = await firstValueFrom(service.signIn(mockCredentials));

    expect(hasExpired(session, Date.now())).toBe(false);
    expect(service.isOpen(session.token)).toBe(true);
    await firstValueFrom(service.signOut(session.token));
    expect(service.isOpen(session.token)).toBe(false);
  });

  it('rejects any other credentials', async () => {
    const signedIn = firstValueFrom(
      new MockSessionService().signIn({ ...mockCredentials, password: 'otra' }),
    );

    await expect(signedIn).rejects.toThrow(mockWrongCredentialsReason);
  });
});
