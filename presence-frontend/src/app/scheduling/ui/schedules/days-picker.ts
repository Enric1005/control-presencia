import { Component, model } from '@angular/core';
import { weekdays } from '../../domain/schedule';

@Component({
  selector: 'app-days-picker',
  template: `
    <div role="group" aria-label="Días que se trabaja">
      <span>Días que se trabaja</span>
      <div class="days">
        @for (day of weekdays; track day.id) {
          <button
            type="button"
            class="secondary"
            [attr.aria-label]="day.name"
            [attr.aria-pressed]="days().includes(day.id)"
            (click)="toggle(day.id)"
          >
            {{ day.letter }}
          </button>
        }
      </div>
    </div>
  `,
  styles: `
    span {
      font-size: 14px;
      font-weight: 600;
    }

    .days {
      display: grid;
      grid-template-columns: repeat(7, minmax(0, 1fr));
      gap: 6px;
      margin-top: 6px;
    }

    button {
      padding: 0;
      font-weight: 700;
      border-radius: 10px;
    }

    button.secondary[aria-pressed='true'] {
      color: var(--surface);
      background: var(--accent);
      border-color: var(--accent);
    }
  `,
})
export class DaysPicker {
  readonly days = model.required<readonly string[]>();

  protected readonly weekdays = weekdays;

  protected toggle(id: string): void {
    const days = this.days();
    this.days.set(days.includes(id) ? days.filter((day) => day !== id) : [...days, id]);
  }
}
