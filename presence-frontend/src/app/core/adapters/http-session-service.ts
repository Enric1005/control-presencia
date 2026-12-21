import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError } from 'rxjs';
import { Credentials, Session } from '../domain/session';
import { SessionService } from '../ports/session-service';
import { bearer } from '../session/authorization-interceptor';
import { toReadableError } from './http-errors';

@Injectable()
export class HttpSessionService implements SessionService {
  private readonly http = inject(HttpClient);

  signIn(credentials: Credentials): Observable<Session> {
    return this.http.post<Session>('/api/sessions', credentials).pipe(catchError(toReadableError));
  }

  signOut(token: string): Observable<void> {
    const headers = { Authorization: bearer(token) };
    return this.http
      .delete<void>(`/api/sessions/${encodeURIComponent(token)}`, { headers })
      .pipe(catchError(toReadableError));
  }
}
