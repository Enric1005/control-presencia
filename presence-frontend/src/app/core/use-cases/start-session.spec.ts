import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import {
  MockSessionService,
  mockCredentials,
  mockWrongCredentialsReason,
} from '../adapters/mock-session-service';
import { sessionService } from '../ports/session-service';
import { CurrentSession } from '../session/current-session';
import { StartSession, missingCredentialsReason } from './start-session';

describe('StartSession', () => {
  let startSession: StartSession;
  let current: CurrentSession;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [{ provide: sessionService, useClass: MockSessionService }],
    });
    startSession = TestBed.inject(StartSession);
    current = TestBed.inject(CurrentSession);
  });

  it('signs in ignoring spaces around the email', async () => {
    const session = await firstValueFrom(
      startSession.signIn({ ...mockCredentials, email: `  ${mockCredentials.email} ` }),
    );

    expect(current.session()).toEqual(session);
  });

  it('asks for the email and the password before trying', async () => {
    await expect(
      firstValueFrom(startSession.signIn({ ...mockCredentials, email: '  ' })),
    ).rejects.toThrow(missingCredentialsReason);
    await expect(
      firstValueFrom(startSession.signIn({ ...mockCredentials, password: '' })),
    ).rejects.toThrow(missingCredentialsReason);
  });

  it('keeps out whoever gives a wrong password', async () => {
    await expect(
      firstValueFrom(startSession.signIn({ ...mockCredentials, password: 'otra' })),
    ).rejects.toThrow(mockWrongCredentialsReason);

    expect(current.session()).toBeNull();
  });
});
