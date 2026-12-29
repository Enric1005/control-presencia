import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Punch, PunchType, Workday } from '../domain/punch';

export interface PunchingService {
  zoneOf(employeeId: string): Observable<string>;
  workdays(employeeId: string, from: string, to: string): Observable<Workday[]>;
  punches(employeeId: string, from: string, to: string): Observable<Punch[]>;
  record(type: PunchType): Observable<Punch>;
}

export const punchingService = new InjectionToken<PunchingService>('PunchingService');
