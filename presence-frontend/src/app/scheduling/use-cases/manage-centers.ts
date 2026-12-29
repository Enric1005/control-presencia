import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map } from 'rxjs';
import { localDateOf, yearOf } from '../../core/domain/calendar';
import { clock } from '../../core/ports/clock';
import { Center, CenterDraft, Holiday } from '../domain/center';
import { centerService } from '../ports/center-service';

@Injectable()
export class ManageCenters {
  private readonly service = inject(centerService);
  private readonly now = inject(clock);

  centers(): Observable<Center[]> {
    return this.service.centers();
  }

  create(draft: CenterDraft): Observable<Center> {
    return this.service.create({ ...draft, closingTime: draft.closingTime || null });
  }

  nextHolidays(center: Center): Observable<Holiday[]> {
    const today = this.todayAt(center);
    const year = yearOf(today);
    return forkJoin([
      this.service.holidays(center.id, year),
      this.service.holidays(center.id, year + 1),
    ]).pipe(map((years) => holidaysFrom(today, years.flat())));
  }

  addHoliday(center: Center, holiday: Holiday): Observable<Holiday> {
    return this.service.addHoliday(center.id, holiday);
  }

  removeHoliday(center: Center, holiday: Holiday): Observable<void> {
    return this.service.removeHoliday(center.id, holiday.date);
  }

  todayAt(center: Center): string {
    return localDateOf(this.now(), center.timeZone);
  }

  lastDayAt(center: Center): string {
    return `${yearOf(this.todayAt(center)) + 1}-12-31`;
  }
}

function holidaysFrom(today: string, holidays: readonly Holiday[]): Holiday[] {
  return holidays
    .filter((holiday) => holiday.date >= today)
    .toSorted((one, other) => one.date.localeCompare(other.date));
}
