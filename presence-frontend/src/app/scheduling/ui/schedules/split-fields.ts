import { Component, WritableSignal, computed, input, signal } from '@angular/core';
import { SplitSchedule } from '../../domain/schedule';
import { SlotsEditor } from '../shared/slots-editor';
import { DaysPicker } from './days-picker';
import { ScheduleKind, defaultWorkingDays } from './schedule-kind';

@Component({
  selector: 'app-split-fields',
  imports: [DaysPicker, SlotsEditor],
  template: `
    <div class="stack">
      <app-days-picker
        [days]="schedule().workingDays"
        (daysChange)="change({ workingDays: $event })"
      />
      <app-slots-editor
        [minimum]="2"
        [slots]="schedule().slots"
        (slotsChange)="change({ slots: $event })"
      />
    </div>
  `,
})
export class SplitFields {
  readonly draft = input.required<WritableSignal<SplitSchedule>>();

  protected readonly schedule = computed(() => this.draft()());

  protected change(part: Partial<SplitSchedule>): void {
    this.draft().set({ ...this.schedule(), ...part });
  }
}

export function splitKind(): ScheduleKind {
  const draft = signal<SplitSchedule>({
    type: 'SPLIT',
    workingDays: defaultWorkingDays,
    slots: [
      { start: '', end: '' },
      { start: '', end: '' },
    ],
    worksOnHolidays: false,
  });
  return { label: 'Partido', fields: SplitFields, draft };
}
