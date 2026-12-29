import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Assignment, AssignmentDraft } from '../domain/assignment';
import { SavedSchedule, Schedule } from '../domain/schedule';

export interface ScheduleService {
  schedules(): Observable<SavedSchedule[]>;
  create(name: string, schedule: Schedule): Observable<SavedSchedule>;
  assignments(): Observable<Assignment[]>;
  assign(draft: AssignmentDraft): Observable<Assignment>;
  endAssignment(id: string, lastDay: string): Observable<void>;
}

export const scheduleService = new InjectionToken<ScheduleService>('ScheduleService');
