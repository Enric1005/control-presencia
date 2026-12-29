import { Injectable, inject, signal } from '@angular/core';
import { Session, hasExpired } from '../domain/session';
import { clock } from '../ports/clock';

const storageKey = 'presence.current-session';

@Injectable({ providedIn: 'root' })
export class CurrentSession {
  private readonly current = signal(storedSession(inject(clock)()));

  readonly session = this.current.asReadonly();

  start(session: Session): void {
    this.current.set(session);
    localStorage.setItem(storageKey, JSON.stringify(session));
  }

  end(): void {
    this.current.set(null);
    localStorage.removeItem(storageKey);
  }
}

function storedSession(now: number): Session | null {
  const stored = localStorage.getItem(storageKey);
  if (stored === null) return null;
  const session: Session = JSON.parse(stored);
  return hasExpired(session, now) ? null : session;
}
