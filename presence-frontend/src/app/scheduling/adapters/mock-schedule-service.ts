import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { Assignment, AssignmentDraft } from '../domain/assignment';
import { SavedSchedule, Schedule } from '../domain/schedule';
import { ScheduleService } from '../ports/schedule-service';

@Injectable()
export class MockScheduleService implements ScheduleService {
  private saved: readonly SavedSchedule[] = [
    {
      id: 'schedule-1',
      name: 'Oficina',
      schedule: {
        type: 'CONTINUOUS',
        workingDays: ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'],
        slot: { start: '08:00', end: '15:00' },
        worksOnHolidays: false,
      },
    },
  ];
  private savedAssignments: readonly Assignment[] = [
    { id: 'assignment-1', scheduleId: 'schedule-1', teamId: 'team-1', from: '2026-12-01' },
  ];

  schedules(): Observable<SavedSchedule[]> {
    return of([...this.saved]);
  }

  create(name: string, schedule: Schedule): Observable<SavedSchedule> {
    const saved = { id: `schedule-${this.saved.length + 1}`, name, schedule };
    this.saved = [...this.saved, saved];
    return of(saved);
  }

  assignments(): Observable<Assignment[]> {
    return of([...this.savedAssignments]);
  }

  assign(draft: AssignmentDraft): Observable<Assignment> {
    const assignment = { id: `assignment-${this.savedAssignments.length + 1}`, ...draft };
    this.savedAssignments = [...this.savedAssignments, assignment];
    return of(assignment);
  }

  endAssignment(id: string, lastDay: string): Observable<void> {
    this.savedAssignments = this.savedAssignments.map((assignment) =>
      assignment.id === id ? { ...assignment, to: lastDay } : assignment,
    );
    return of(undefined);
  }
}
