import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { ExceptionDraft, Guard, GuardDraft, ScheduleException } from '../domain/schedule-change';

export interface ScheduleChangeService {
  guards(): Observable<Guard[]>;
  createGuard(draft: GuardDraft): Observable<Guard>;
  removeGuard(id: string): Observable<void>;
  exceptions(): Observable<ScheduleException[]>;
  createException(draft: ExceptionDraft): Observable<ScheduleException>;
  removeException(id: string): Observable<void>;
}

export const scheduleChangeService = new InjectionToken<ScheduleChangeService>(
  'ScheduleChangeService',
);
