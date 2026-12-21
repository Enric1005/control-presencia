import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Credentials, Session } from '../domain/session';

export interface SessionService {
  signIn(credentials: Credentials): Observable<Session>;
  signOut(token: string): Observable<void>;
}

export const sessionService = new InjectionToken<SessionService>('SessionService');
