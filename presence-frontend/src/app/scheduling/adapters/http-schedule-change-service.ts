import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Api } from '../../core/adapters/api';
import { ExceptionDraft, Guard, GuardDraft, ScheduleException } from '../domain/schedule-change';
import { ScheduleChangeService } from '../ports/schedule-change-service';

@Injectable()
export class HttpScheduleChangeService implements ScheduleChangeService {
  private readonly api = inject(Api);

  guards(): Observable<Guard[]> {
    return this.api.get('/guards');
  }

  createGuard(draft: GuardDraft): Observable<Guard> {
    return this.api.post('/guards', draft);
  }

  removeGuard(id: string): Observable<void> {
    return this.api.delete(`/guards/${id}`);
  }

  exceptions(): Observable<ScheduleException[]> {
    return this.api.get('/exceptions');
  }

  createException(draft: ExceptionDraft): Observable<ScheduleException> {
    return this.api.post('/exceptions', draft);
  }

  removeException(id: string): Observable<void> {
    return this.api.delete(`/exceptions/${id}`);
  }
}
