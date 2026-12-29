import { Injectable, inject } from '@angular/core';
import { Observable, map, switchMap } from 'rxjs';
import { Api } from '../../core/adapters/api';
import { Punch, PunchType, Workday } from '../domain/punch';
import { PunchingService } from '../ports/punching-service';

@Injectable()
export class HttpPunchingService implements PunchingService {
  private readonly api = inject(Api);

  zoneOf(employeeId: string): Observable<string> {
    return this.api.get<{ centerId: string }>(`/employees/${employeeId}`).pipe(
      switchMap(({ centerId }) => this.api.get<{ timeZone: string }>(`/centers/${centerId}`)),
      map(({ timeZone }) => timeZone),
    );
  }

  workdays(employeeId: string, from: string, to: string): Observable<Workday[]> {
    return this.api.get<Workday[]>('/workdays', { employeeId, from, to });
  }

  punches(employeeId: string, from: string, to: string): Observable<Punch[]> {
    return this.api.get<Punch[]>('/punches', { employeeId, from, to });
  }

  record(type: PunchType): Observable<Punch> {
    return this.api.post<Punch>('/punches', { type });
  }
}
