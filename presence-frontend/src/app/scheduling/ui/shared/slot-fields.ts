import { Component, input, model } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { TimeSlot } from '../../domain/schedule';

@Component({
  selector: 'app-slot-fields',
  imports: [FormsModule],
  template: `
    <div class="row">
      <label class="field">
        {{ prefix() }}Entrada
        <input
          type="time"
          [ngModelOptions]="{ standalone: true }"
          [ngModel]="slot().start"
          (ngModelChange)="change({ start: $event })"
        />
      </label>
      <label class="field">
        {{ prefix() }}Salida
        <input
          type="time"
          [ngModelOptions]="{ standalone: true }"
          [ngModel]="slot().end"
          (ngModelChange)="change({ end: $event })"
        />
      </label>
    </div>
  `,
})
export class SlotFields {
  readonly slot = model.required<TimeSlot>();
  readonly prefix = input('');

  protected change(part: Partial<TimeSlot>): void {
    this.slot.set({ ...this.slot(), ...part });
  }
}
