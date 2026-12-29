import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Observable, firstValueFrom } from 'rxjs';
import { Api } from './api';

describe('Api', () => {
  let api: Api;
  let server: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(Api);
    server = TestBed.inject(HttpTestingController);
  });

  afterEach(() => server.verify());

  it('asks with the parameters in the address', async () => {
    const answer = firstValueFrom(api.get<string[]>('/guards', { employeeId: 'a b' }));

    server.expectOne('/api/guards?employeeId=a%20b').flush(['guard-1']);

    expect(await answer).toEqual(['guard-1']);
  });

  const requests: [string, () => Observable<unknown>][] = [
    ['GET', () => api.get('/teams')],
    ['POST', () => api.post('/teams', {})],
    ['PUT', () => api.put('/teams', {})],
    ['DELETE', () => api.delete('/teams')],
  ];

  it.each(requests)('passes on the sentence of the server after a %s', async (method, send) => {
    const answer = firstValueFrom(send());

    const request = server.expectOne('/api/teams');
    expect(request.request.method).toBe(method);
    request.flush('El equipo no existe', { status: 400, statusText: 'Bad Request' });

    await expect(answer).rejects.toThrow('El equipo no existe');
  });
});
