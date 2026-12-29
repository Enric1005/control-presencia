import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Api } from '../../core/adapters/api';
import { Assignment, AssignmentDraft } from '../domain/assignment';
import { SavedSchedule, Schedule } from '../domain/schedule';
import { ScheduleService } from '../ports/schedule-service';

@Injectable()
export class HttpScheduleService implements ScheduleService {
  private readonly api = inject(Api);

  schedules(): Observable<SavedSchedule[]> {
    return this.api.get('/schedules');
  }

  create(name: string, schedule: Schedule): Observable<SavedSchedule> {
    return this.api.post('/schedules', { name, schedule });
  }

  assignments(): Observable<Assignment[]> {
    return this.api.get('/assignments');
  }

  assign(draft: AssignmentDraft): Observable<Assignment> {
    return this.api.post('/assignments', draft);
  }

  endAssignment(id: string, lastDay: string): Observable<void> {
    return this.api.post(`/assignments/${id}/end`, { to: lastDay });
  }
}
