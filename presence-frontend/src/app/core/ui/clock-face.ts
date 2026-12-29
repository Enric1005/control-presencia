import { Component, computed, input } from '@angular/core';

const minutesInDial = 12 * 60;

@Component({
  selector: 'app-clock-face',
  template: `
    <svg viewBox="-100 -100 200 200" aria-hidden="true">
      <circle class="ring" r="96" />
      <circle class="dial" r="84" />
      @for (mark of marks; track mark) {
        <line y1="-74" y2="-66" [attr.transform]="'rotate(' + mark + ')'" />
      }
      <line class="hour" y1="8" y2="-40" [attr.transform]="'rotate(' + hourAngle() + ')'" />
      <line class="minute" y1="8" y2="-60" [attr.transform]="'rotate(' + minuteAngle() + ')'" />
      <circle class="pin" r="6" />
    </svg>
  `,
  styles: `
    :host {
      display: block;
    }

    svg {
      display: block;
      width: 100%;
    }

    .ring {
      fill: var(--accent-ring);
    }

    .dial {
      fill: var(--punch);
    }

    line {
      stroke: var(--punch-ink);
      stroke-width: 4;
      stroke-linecap: round;
    }

    .hour {
      stroke-width: 9;
    }

    .minute {
      stroke-width: 6;
    }

    .pin {
      fill: var(--punch-ink);
    }
  `,
})
export class ClockFace {
  readonly time = input.required<string>();

  protected readonly marks = Array.from({ length: 12 }, (_, hour) => hour * 30);
  protected readonly minuteAngle = computed(() => (minutesIn(this.time()) % 60) * 6);
  protected readonly hourAngle = computed(
    () => ((minutesIn(this.time()) % minutesInDial) / minutesInDial) * 360,
  );
}

function minutesIn(time: string): number {
  const [hours, minutes] = time.split(':').map(Number);
  return hours * 60 + minutes;
}
