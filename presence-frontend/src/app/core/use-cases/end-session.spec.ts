import { TestBed } from '@angular/core/testing';
import { firstValueFrom, throwError } from 'rxjs';
import { MockSessionService, mockCredentials } from '../adapters/mock-session-service';
import { sessionService } from '../ports/session-service';
import { CurrentSession } from '../session/current-session';
import { EndSession } from './end-session';

describe('EndSession', () => {
  let service: MockSessionService;
  let endSession: EndSession;
  let current: CurrentSession;

  beforeEach(() => {
    localStorage.clear();
    service = new MockSessionService();
    TestBed.configureTestingModule({ providers: [{ provide: sessionService, useValue: service }] });
    endSession = TestBed.inject(EndSession);
    current = TestBed.inject(CurrentSession);
  });

  async function signedIn(): Promise<string> {
    const session = await firstValueFrom(service.signIn(mockCredentials));
    current.start(session);
    return session.token;
  }

  it('signs out here and in the server', async () => {
    const token = await signedIn();

    await firstValueFrom(endSession.signOut());

    expect(current.session()).toBeNull();
    expect(service.isOpen(token)).toBe(false);
  });

  it('signs out here even when the server does not answer', async () => {
    await signedIn();
    vi.spyOn(service, 'signOut').mockReturnValueOnce(throwError(() => new Error('Sin conexión')));

    await firstValueFrom(endSession.signOut());

    expect(current.session()).toBeNull();
  });
});
