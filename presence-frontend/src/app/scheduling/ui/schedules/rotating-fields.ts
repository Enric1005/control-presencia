import { Component, WritableSignal, computed, input, signal } from '@angular/core';
import { RotatingSchedule, TimeSlot } from '../../domain/schedule';
import { shiftOf } from '../../domain/shift';
import { SlotFields } from '../shared/slot-fields';
import { ScheduleKind } from './schedule-kind';

@Component({
  selector: 'app-rotating-fields',
  imports: [SlotFields],
  templateUrl: './rotating-fields.html',
  styleUrl: './rotating-fields.css',
})
export class RotatingFields {
  readonly draft = input.required<WritableSignal<RotatingSchedule>>();

  protected readonly schedule = computed(() => this.draft()());

  protected readonly slot = signal<TimeSlot>({ start: '', end: '' });
  protected readonly shifts = computed(() => this.schedule().cycle.map(shiftOf));

  protected add(day: TimeSlot | null): void {
    this.setCycle([...this.schedule().cycle, day]);
  }

  protected removeLast(): void {
    this.setCycle(this.schedule().cycle.slice(0, -1));
  }

  private setCycle(cycle: RotatingSchedule['cycle']): void {
    this.draft().set({ ...this.schedule(), cycle });
  }
}

export function rotatingKind(): ScheduleKind {
  const draft = signal<RotatingSchedule>({ type: 'ROTATING', cycle: [], worksOnHolidays: false });
  return { label: 'Turnos', fields: RotatingFields, draft };
}
