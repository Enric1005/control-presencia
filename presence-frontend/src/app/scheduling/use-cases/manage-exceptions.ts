import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map } from 'rxjs';
import { localDateOf, shortDate } from '../../core/domain/calendar';
import { clock } from '../../core/ports/clock';
import { Directory } from '../domain/directory';
import { hoursText } from '../domain/schedule';
import { ExceptionDraft, ScheduleException } from '../domain/schedule-change';
import { scheduleChangeService } from '../ports/schedule-change-service';
import { LoadDirectory } from './load-directory';

export interface ExceptionRow {
  readonly exception: ScheduleException;
  readonly employee: string;
  readonly days: string;
  readonly change: string;
  readonly hasStarted: boolean;
}

export interface ExceptionBoard {
  readonly directory: Directory;
  readonly rows: readonly ExceptionRow[];
}

@Injectable()
export class ManageExceptions {
  private readonly service = inject(scheduleChangeService);
  private readonly directory = inject(LoadDirectory);
  private readonly now = inject(clock);

  board(): Observable<ExceptionBoard> {
    return forkJoin([this.directory.directory(), this.service.exceptions()]).pipe(
      map(([directory, exceptions]) => ({
        directory,
        rows: exceptions
          .toSorted((one, other) => other.from.localeCompare(one.from))
          .map((exception) => this.rowOf(exception, directory)),
      })),
    );
  }

  create(draft: ExceptionDraft): Observable<ScheduleException> {
    return this.service.createException(draft);
  }

  remove(exception: ScheduleException): Observable<void> {
    return this.service.removeException(exception.id);
  }

  private rowOf(exception: ScheduleException, directory: Directory): ExceptionRow {
    const today = localDateOf(this.now(), directory.zoneOf(exception.employeeId));
    return {
      exception,
      employee: directory.employeeName(exception.employeeId),
      days: daysText(exception),
      change: `${exception.slots.length === 0 ? 'Libre' : hoursText(exception.slots)}. ${exception.reason}`,
      hasStarted: exception.from <= today,
    };
  }
}

function daysText({ from, to }: ScheduleException): string {
  return from === to ? shortDate(from) : `${shortDate(from)} a ${shortDate(to)}`;
}
