import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { SavedSchedule, Schedule } from '../domain/schedule';
import { scheduleService } from '../ports/schedule-service';

@Injectable()
export class ManageSchedules {
  private readonly service = inject(scheduleService);

  schedules(): Observable<SavedSchedule[]> {
    return this.service.schedules();
  }

  create(name: string, schedule: Schedule): Observable<SavedSchedule> {
    return this.service.create(name, schedule);
  }
}
