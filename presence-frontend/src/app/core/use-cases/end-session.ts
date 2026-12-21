import { Injectable, inject } from '@angular/core';
import { Observable, catchError, of } from 'rxjs';
import { sessionService } from '../ports/session-service';
import { CurrentSession } from '../session/current-session';

@Injectable({ providedIn: 'root' })
export class EndSession {
  private readonly sessions = inject(sessionService);
  private readonly current = inject(CurrentSession);

  signOut(): Observable<void> {
    const session = this.current.session();
    this.current.end();
    if (session === null) return of(undefined);
    return this.sessions.signOut(session.token).pipe(catchError(() => of(undefined)));
  }
}
