import { Component, WritableSignal, computed, input, signal } from '@angular/core';
import { ContinuousSchedule } from '../../domain/schedule';
import { SlotFields } from '../shared/slot-fields';
import { DaysPicker } from './days-picker';
import { ScheduleKind, defaultWorkingDays } from './schedule-kind';

@Component({
  selector: 'app-continuous-fields',
  imports: [DaysPicker, SlotFields],
  template: `
    <div class="stack">
      <app-days-picker
        [days]="schedule().workingDays"
        (daysChange)="change({ workingDays: $event })"
      />
      <app-slot-fields [slot]="schedule().slot" (slotChange)="change({ slot: $event })" />
    </div>
  `,
})
export class ContinuousFields {
  readonly draft = input.required<WritableSignal<ContinuousSchedule>>();

  protected readonly schedule = computed(() => this.draft()());

  protected change(part: Partial<ContinuousSchedule>): void {
    this.draft().set({ ...this.schedule(), ...part });
  }
}

export function continuousKind(): ScheduleKind {
  const draft = signal<ContinuousSchedule>({
    type: 'CONTINUOUS',
    workingDays: defaultWorkingDays,
    slot: { start: '', end: '' },
    worksOnHolidays: false,
  });
  return { label: 'Corrido', fields: ContinuousFields, draft };
}
