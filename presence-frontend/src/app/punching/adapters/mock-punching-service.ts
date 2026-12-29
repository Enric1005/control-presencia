import { Injectable, inject } from '@angular/core';
import { Observable, of } from 'rxjs';
import { instantOf, localDateOf, plusDays } from '../../core/domain/calendar';
import { clock } from '../../core/ports/clock';
import { Punch, PunchType, Workday } from '../domain/punch';
import { PunchingService } from '../ports/punching-service';

export const mockZone = 'Atlantic/Canary';

@Injectable()
export class MockPunchingService implements PunchingService {
  private readonly now = inject(clock);
  private recorded: readonly Punch[] = [];

  zoneOf(): Observable<string> {
    return of(mockZone);
  }

  workdays(_employeeId: string, from: string, to: string): Observable<Workday[]> {
    const dates: string[] = [];
    for (let date = from; date <= to; date = plusDays(date, 1)) dates.push(date);
    return of(dates.map(splitWorkday));
  }

  punches(): Observable<Punch[]> {
    return of([...this.recorded]);
  }

  record(type: PunchType): Observable<Punch> {
    const punch: Punch = {
      id: `punch-${this.recorded.length + 1}`,
      workdayDate: localDateOf(this.now(), mockZone),
      type,
      at: new Date(this.now()).toISOString(),
      origin: 'WEB',
    };
    this.recorded = [...this.recorded, punch];
    return of(punch);
  }
}

function splitWorkday(date: string): Workday {
  return {
    date,
    slots: [
      {
        startsAt: instantOf(date, '08:00', mockZone),
        endsAt: instantOf(date, '13:00', mockZone),
      },
      {
        startsAt: instantOf(date, '15:00', mockZone),
        endsAt: instantOf(date, '18:00', mockZone),
      },
    ],
  };
}
