import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { yearOf } from '../../core/domain/calendar';
import { Center, CenterDraft, Holiday } from '../domain/center';
import { CenterService } from '../ports/center-service';

@Injectable()
export class MockCenterService implements CenterService {
  private saved: readonly Center[] = [
    { id: 'center-1', name: 'Tienda Centro', timeZone: 'Atlantic/Canary', closingTime: '19:00' },
    { id: 'center-2', name: 'Almacén Sur', timeZone: 'Atlantic/Canary', closingTime: null },
  ];
  private holidaysByCenter: Readonly<Record<string, readonly Holiday[]>> = {
    'center-1': [
      { date: '2027-01-01', name: 'Año Nuevo' },
      { date: '2027-01-06', name: 'Reyes' },
    ],
  };

  centers(): Observable<Center[]> {
    return of([...this.saved]);
  }

  create(draft: CenterDraft): Observable<Center> {
    const center = { id: `center-${this.saved.length + 1}`, ...draft };
    this.saved = [...this.saved, center];
    return of(center);
  }

  holidays(centerId: string, year: number): Observable<Holiday[]> {
    return of(this.holidaysOf(centerId).filter((holiday) => yearOf(holiday.date) === year));
  }

  addHoliday(centerId: string, holiday: Holiday): Observable<Holiday> {
    this.replaceHolidays(centerId, [...this.holidaysOf(centerId), holiday]);
    return of(holiday);
  }

  removeHoliday(centerId: string, date: string): Observable<void> {
    this.replaceHolidays(
      centerId,
      this.holidaysOf(centerId).filter((holiday) => holiday.date !== date),
    );
    return of(undefined);
  }

  private holidaysOf(centerId: string): readonly Holiday[] {
    return this.holidaysByCenter[centerId] ?? [];
  }

  private replaceHolidays(centerId: string, holidays: readonly Holiday[]): void {
    this.holidaysByCenter = { ...this.holidaysByCenter, [centerId]: holidays };
  }
}
