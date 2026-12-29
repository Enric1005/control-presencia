import { Component, input } from '@angular/core';
import { Timeline } from '../domain/timeline';

const minLabelWidth = 18;

@Component({
  selector: 'app-hour-line',
  templateUrl: './hour-line.html',
  styleUrl: './hour-line.css',
})
export class HourLine {
  readonly timeline = input.required<Timeline>();

  protected readonly labelWidth = minLabelWidth;
}
