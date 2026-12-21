import { Injectable, inject } from '@angular/core';
import { Observable, tap, throwError } from 'rxjs';
import { Credentials, Session } from '../domain/session';
import { sessionService } from '../ports/session-service';
import { CurrentSession } from '../session/current-session';

export const missingCredentialsReason = 'Escribe tu correo y tu contraseña';

@Injectable({ providedIn: 'root' })
export class StartSession {
  private readonly sessions = inject(sessionService);
  private readonly current = inject(CurrentSession);

  signIn(credentials: Credentials): Observable<Session> {
    const email = credentials.email.trim();
    if (email.length === 0 || credentials.password.length === 0)
      return throwError(() => new Error(missingCredentialsReason));
    return this.sessions
      .signIn({ email, password: credentials.password })
      .pipe(tap((session) => this.current.start(session)));
  }
}
