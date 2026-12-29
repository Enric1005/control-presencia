import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map } from 'rxjs';
import { localDateOf, shortDate } from '../../core/domain/calendar';
import { clock } from '../../core/ports/clock';
import { Assignment, AssignmentDraft } from '../domain/assignment';
import { Directory } from '../domain/directory';
import { scheduleService } from '../ports/schedule-service';
import { LoadDirectory } from './load-directory';

export interface AssignmentRow {
  readonly assignment: Assignment;
  readonly schedule: string;
  readonly target: string;
  readonly from: string;
  readonly to: string;
  readonly hasEnded: boolean;
}

export interface AssignmentBoard {
  readonly directory: Directory;
  readonly rows: readonly AssignmentRow[];
}

@Injectable()
export class ManageAssignments {
  private readonly service = inject(scheduleService);
  private readonly directory = inject(LoadDirectory);
  private readonly now = inject(clock);

  board(): Observable<AssignmentBoard> {
    return forkJoin([this.directory.directory(), this.service.assignments()]).pipe(
      map(([directory, assignments]) => ({
        directory,
        rows: this.rowsOf(assignments, directory),
      })),
    );
  }

  assign(draft: AssignmentDraft): Observable<Assignment> {
    return this.service.assign(draft);
  }

  end(assignment: Assignment, lastDay: string): Observable<void> {
    return this.service.endAssignment(assignment.id, lastDay);
  }

  private rowsOf(assignments: readonly Assignment[], directory: Directory): AssignmentRow[] {
    const today = localDateOf(this.now(), 'Atlantic/Canary');
    return assignments
      .map((assignment) => rowOf(assignment, directory, today))
      .toSorted((one, other) => other.assignment.from.localeCompare(one.assignment.from))
      .toSorted((one, other) => Number(one.hasEnded) - Number(other.hasEnded));
  }
}

function rowOf(assignment: Assignment, directory: Directory, today: string): AssignmentRow {
  return {
    assignment,
    schedule: directory.scheduleName(assignment.scheduleId),
    target: targetOf(assignment, directory),
    from: shortDate(assignment.from),
    to: assignment.to ? shortDate(assignment.to) : 'Sin fin',
    hasEnded: assignment.to !== undefined && assignment.to < today,
  };
}

function targetOf(assignment: Assignment, directory: Directory): string {
  if (assignment.employeeId) return directory.employeeName(assignment.employeeId);
  return directory.teamLabel(assignment.teamId!);
}
