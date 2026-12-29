export interface AssignmentDraft {
  readonly scheduleId: string;
  readonly employeeId?: string;
  readonly teamId?: string;
  readonly from: string;
  readonly to?: string;
}

export interface Assignment extends AssignmentDraft {
  readonly id: string;
}
