import { Signal, Type } from '@angular/core';
import { Schedule } from '../../domain/schedule';

export interface ScheduleKind {
  readonly label: string;
  readonly fields: Type<unknown>;
  readonly draft: Signal<Schedule>;
}

export const defaultWorkingDays = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'];
