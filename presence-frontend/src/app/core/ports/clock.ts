import { InjectionToken } from '@angular/core';

export type Clock = () => number;

export const clock = new InjectionToken<Clock>('Clock', {
  providedIn: 'root',
  factory: () => () => Date.now(),
});
