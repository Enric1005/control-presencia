import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map, throwError } from 'rxjs';
import {
  instantOf,
  localDateOf,
  localTimeOf,
  shortDate,
  shortTime,
} from '../../core/domain/calendar';
import { clock } from '../../core/ports/clock';
import { Directory } from '../domain/directory';
import { Guard } from '../domain/schedule-change';
import { scheduleChangeService } from '../ports/schedule-change-service';
import { LoadDirectory } from './load-directory';

export const missingGuardReason = 'Elige el empleado y cuándo empieza y acaba la guardia';

export interface GuardTimes {
  readonly employeeId: string;
  readonly startDate: string;
  readonly startTime: string;
  readonly endDate: string;
  readonly endTime: string;
}

export interface GuardRow {
  readonly guard: Guard;
  readonly employee: string;
  readonly start: string;
  readonly end: string;
  readonly hasStarted: boolean;
}

export interface GuardBoard {
  readonly directory: Directory;
  readonly rows: readonly GuardRow[];
}

@Injectable()
export class ManageGuards {
  private readonly service = inject(scheduleChangeService);
  private readonly directory = inject(LoadDirectory);
  private readonly now = inject(clock);

  board(): Observable<GuardBoard> {
    return forkJoin([this.directory.directory(), this.service.guards()]).pipe(
      map(([directory, guards]) => ({
        directory,
        rows: guards
          .toSorted((one, other) => Date.parse(other.startsAt) - Date.parse(one.startsAt))
          .map((guard) => this.rowOf(guard, directory)),
      })),
    );
  }

  create(times: GuardTimes, directory: Directory): Observable<Guard> {
    if (Object.values(times).includes('')) return throwError(() => new Error(missingGuardReason));
    const zone = directory.zoneOf(times.employeeId);
    return this.service.createGuard({
      employeeId: times.employeeId,
      startsAt: instantOf(times.startDate, times.startTime, zone),
      endsAt: instantOf(times.endDate, times.endTime, zone),
    });
  }

  remove(guard: Guard): Observable<void> {
    return this.service.removeGuard(guard.id);
  }

  private rowOf(guard: Guard, directory: Directory): GuardRow {
    const zone = directory.zoneOf(guard.employeeId);
    return {
      guard,
      employee: directory.employeeName(guard.employeeId),
      start: momentText(guard.startsAt, zone),
      end: momentText(guard.endsAt, zone),
      hasStarted: Date.parse(guard.startsAt) <= this.now(),
    };
  }
}

function momentText(instant: string, zone: string): string {
  return `${shortDate(localDateOf(instant, zone))}, ${shortTime(localTimeOf(instant, zone))}`;
}
