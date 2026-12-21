import { Injectable } from '@angular/core';
import { Observable, of, throwError } from 'rxjs';
import { Credentials, Session } from '../domain/session';
import { SessionService } from '../ports/session-service';

export const mockCredentials: Credentials = { email: 'ana@example.com', password: '12345678' };
export const mockWrongCredentialsReason = 'El correo o la contraseña no son correctos';

const sessionMillis = 7 * 24 * 60 * 60 * 1000;

@Injectable()
export class MockSessionService implements SessionService {
  private openTokens: readonly string[] = [];
  private startedCount = 0;

  signIn(credentials: Credentials): Observable<Session> {
    if (!isKnown(credentials)) return throwError(() => new Error(mockWrongCredentialsReason));
    this.startedCount++;
    const token = `mock-token-${this.startedCount}`;
    this.openTokens = [...this.openTokens, token];
    return of({
      token,
      accountId: 'mock-account-1',
      employeeId: 'mock-employee-1',
      expiresAt: new Date(Date.now() + sessionMillis).toISOString(),
    });
  }

  signOut(token: string): Observable<void> {
    this.openTokens = this.openTokens.filter((candidate) => candidate !== token);
    return of(undefined);
  }

  isOpen(token: string): boolean {
    return this.openTokens.includes(token);
  }
}

function isKnown(credentials: Credentials): boolean {
  return (
    credentials.email === mockCredentials.email && credentials.password === mockCredentials.password
  );
}
