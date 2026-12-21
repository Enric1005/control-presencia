import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { sessionWith } from '../testing/sessions';
import { authorization } from './authorization-interceptor';
import { CurrentSession } from './current-session';
import { signInPath } from './require-session';

describe('authorization', () => {
  let http: HttpClient;
  let server: HttpTestingController;
  let current: CurrentSession;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authorization])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    server = TestBed.inject(HttpTestingController);
    current = TestBed.inject(CurrentSession);
  });

  afterEach(() => server.verify());

  it('sends the token of the session with each request', async () => {
    current.start(sessionWith({}));
    const answer = firstValueFrom(http.get('/api/schedules'));

    const request = server.expectOne('/api/schedules');
    expect(request.request.headers.get('Authorization')).toBe('Bearer token-1');
    request.flush([]);

    await answer;
  });

  it('sends nothing without a session', async () => {
    const answer = firstValueFrom(http.post('/api/sessions', {}));

    const request = server.expectOne('/api/sessions');
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush({});

    await answer;
  });

  it('keeps a token given by hand', async () => {
    current.start(sessionWith({}));
    const answer = firstValueFrom(
      http.delete('/api/sessions/token-0', { headers: { Authorization: 'Bearer token-0' } }),
    );

    const request = server.expectOne('/api/sessions/token-0');
    expect(request.request.headers.get('Authorization')).toBe('Bearer token-0');
    request.flush(null);

    await answer;
  });

  it('ends the session and asks to sign in again when the token is no longer valid', async () => {
    current.start(sessionWith({}));
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    const answer = firstValueFrom(http.get('/api/schedules'));

    server
      .expectOne('/api/schedules')
      .flush('Tu sesión ha caducado', { status: 401, statusText: 'Unauthorized' });

    await expect(answer).rejects.toBeTruthy();
    expect(current.session()).toBeNull();
    expect(navigate).toHaveBeenCalledWith(signInPath);
  });

  it('keeps the session on other errors', async () => {
    current.start(sessionWith({}));
    const answer = firstValueFrom(http.get('/api/schedules'));

    server
      .expectOne('/api/schedules')
      .flush('No tienes permiso para hacer esto', { status: 403, statusText: 'Forbidden' });

    await expect(answer).rejects.toBeTruthy();
    expect(current.session()).not.toBeNull();
  });
});
