import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Center, CenterDraft, Holiday } from '../domain/center';

export interface CenterService {
  centers(): Observable<Center[]>;
  create(draft: CenterDraft): Observable<Center>;
  holidays(centerId: string, year: number): Observable<Holiday[]>;
  addHoliday(centerId: string, holiday: Holiday): Observable<Holiday>;
  removeHoliday(centerId: string, date: string): Observable<void>;
}

export const centerService = new InjectionToken<CenterService>('CenterService');
