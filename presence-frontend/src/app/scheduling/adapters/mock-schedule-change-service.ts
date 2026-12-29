import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { ExceptionDraft, Guard, GuardDraft, ScheduleException } from '../domain/schedule-change';
import { ScheduleChangeService } from '../ports/schedule-change-service';

@Injectable()
export class MockScheduleChangeService implements ScheduleChangeService {
  private savedGuards: readonly Guard[] = [];
  private savedExceptions: readonly ScheduleException[] = [];
  private createdCount = 0;

  guards(): Observable<Guard[]> {
    return of([...this.savedGuards]);
  }

  createGuard(draft: GuardDraft): Observable<Guard> {
    const guard = { id: this.nextId('guard'), ...draft };
    this.savedGuards = [...this.savedGuards, guard];
    return of(guard);
  }

  removeGuard(id: string): Observable<void> {
    this.savedGuards = this.savedGuards.filter((guard) => guard.id !== id);
    return of(undefined);
  }

  exceptions(): Observable<ScheduleException[]> {
    return of([...this.savedExceptions]);
  }

  createException(draft: ExceptionDraft): Observable<ScheduleException> {
    const exception = { id: this.nextId('exception'), ...draft, slots: draft.slots ?? [] };
    this.savedExceptions = [...this.savedExceptions, exception];
    return of(exception);
  }

  removeException(id: string): Observable<void> {
    this.savedExceptions = this.savedExceptions.filter((exception) => exception.id !== id);
    return of(undefined);
  }

  private nextId(kind: string): string {
    this.createdCount++;
    return `${kind}-${this.createdCount}`;
  }
}
