import { Component, computed, input } from '@angular/core';
import { SavedSchedule } from '../../domain/schedule';
import { summaryOf } from '../../domain/schedule-summary';

@Component({
  selector: 'app-schedule-card',
  templateUrl: './schedule-card.html',
  styleUrl: './schedule-card.css',
})
export class ScheduleCard {
  readonly schedule = input.required<SavedSchedule>();

  protected readonly summary = computed(() => summaryOf(this.schedule().schedule));
}
