import { TimeSlot } from './schedule';

export interface GuardDraft {
  readonly employeeId: string;
  readonly startsAt: string;
  readonly endsAt: string;
}

export interface Guard extends GuardDraft {
  readonly id: string;
}

export interface ExceptionDraft {
  readonly employeeId: string;
  readonly from: string;
  readonly to: string;
  readonly reason: string;
  readonly slots?: readonly TimeSlot[];
}

export interface ScheduleException extends ExceptionDraft {
  readonly id: string;
  readonly slots: readonly TimeSlot[];
}
