import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { sessionWith } from '../testing/sessions';
import { HttpSessionService } from './http-session-service';

describe('HttpSessionService', () => {
  const credentials = { email: 'ana@example.com', password: '12345678' };
  let service: HttpSessionService;
  let server: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [HttpSessionService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(HttpSessionService);
    server = TestBed.inject(HttpTestingController);
  });

  afterEach(() => server.verify());

  it('signs in with the credentials', async () => {
    const signedIn = firstValueFrom(service.signIn(credentials));

    const request = server.expectOne('/api/sessions');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(credentials);
    request.flush(sessionWith({}), { status: 201, statusText: 'Created' });

    expect(await signedIn).toEqual(sessionWith({}));
  });

  it('passes on why the sign in failed', async () => {
    const signedIn = firstValueFrom(service.signIn(credentials));

    server
      .expectOne('/api/sessions')
      .flush('El correo o la contraseña no son correctos', {
        status: 401,
        statusText: 'Unauthorized',
      });

    await expect(signedIn).rejects.toThrow('El correo o la contraseña no son correctos');
  });

  it('closes the session of the token', async () => {
    const signedOut = firstValueFrom(service.signOut('token-1'));

    const request = server.expectOne('/api/sessions/token-1');
    expect(request.request.method).toBe('DELETE');
    expect(request.request.headers.get('Authorization')).toBe('Bearer token-1');
    request.flush(null, { status: 204, statusText: 'No Content' });

    await signedOut;
  });
});
