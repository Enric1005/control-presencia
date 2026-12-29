import { Component, input, model } from '@angular/core';
import { TimeSlot } from '../../domain/schedule';
import { SlotFields } from './slot-fields';

const emptySlot: TimeSlot = { start: '', end: '' };

@Component({
  selector: 'app-slots-editor',
  imports: [SlotFields],
  template: `
    <div class="stack">
      @for (slot of slots(); track $index) {
        <app-slot-fields
          [slot]="slot"
          [prefix]="slots().length > 1 ? 'Tramo ' + ($index + 1) + ': ' : ''"
          (slotChange)="replace($index, $event)"
        />
      }
      <div class="buttons">
        <button type="button" class="secondary small" (click)="add()">Añadir otro tramo</button>
        @if (slots().length > minimum()) {
          <button type="button" class="secondary small" (click)="removeLast()">
            Quitar el último
          </button>
        }
      </div>
    </div>
  `,
  styles: `
    .buttons {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }
  `,
})
export class SlotsEditor {
  readonly slots = model.required<readonly TimeSlot[]>();
  readonly minimum = input.required<number>();

  protected replace(position: number, slot: TimeSlot): void {
    this.slots.set(this.slots().with(position, slot));
  }

  protected add(): void {
    this.slots.set([...this.slots(), emptySlot]);
  }

  protected removeLast(): void {
    this.slots.set(this.slots().slice(0, -1));
  }
}
