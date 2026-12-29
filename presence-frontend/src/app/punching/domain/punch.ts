export type PunchType = 'IN' | 'OUT';

export interface Punch {
  readonly id: string;
  readonly workdayDate: string;
  readonly type: PunchType;
  readonly at: string;
  readonly origin: 'WEB' | 'TERMINAL' | 'MANUAL' | 'AUTOMATIC';
}

export interface WorkdaySlot {
  readonly startsAt: string;
  readonly endsAt: string;
}

export interface Workday {
  readonly date: string;
  readonly slots: readonly WorkdaySlot[];
}

export interface PunchingRecord {
  readonly zone: string;
  readonly workdays: readonly Workday[];
  readonly punches: readonly Punch[];
}
