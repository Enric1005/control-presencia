import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map, switchMap } from 'rxjs';
import { localDateOf, plusDays } from '../../core/domain/calendar';
import { clock } from '../../core/ports/clock';
import { Punch, PunchType, PunchingRecord } from '../domain/punch';
import { punchingService } from '../ports/punching-service';

@Injectable()
export class FollowPunching {
  private readonly service = inject(punchingService);
  private readonly now = inject(clock);

  recordOf(employeeId: string): Observable<PunchingRecord> {
    return this.service
      .zoneOf(employeeId)
      .pipe(switchMap((zone) => this.recordAround(employeeId, zone)));
  }

  punch(type: PunchType): Observable<Punch> {
    return this.service.record(type);
  }

  private recordAround(employeeId: string, zone: string): Observable<PunchingRecord> {
    const today = localDateOf(this.now(), zone);
    const from = plusDays(today, -1);
    const to = plusDays(today, 1);
    return forkJoin({
      workdays: this.service.workdays(employeeId, from, to),
      punches: this.service.punches(employeeId, from, to),
    }).pipe(map((found) => ({ zone, ...found })));
  }
}
