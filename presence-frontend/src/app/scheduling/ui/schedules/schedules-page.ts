import { Component, inject, signal } from '@angular/core';
import { Icon } from '../../../core/ui/icon';
import { Loaded } from '../../../core/ui/loaded';
import { SavedSchedule } from '../../domain/schedule';
import { ManageSchedules } from '../../use-cases/manage-schedules';
import { NewScheduleForm } from './new-schedule-form';
import { ScheduleCard } from './schedule-card';

@Component({
  selector: 'app-schedules-page',
  imports: [Icon, NewScheduleForm, ScheduleCard],
  templateUrl: './schedules-page.html',
})
export class SchedulesPage {
  private readonly manageSchedules = inject(ManageSchedules);
  private readonly loaded = new Loaded<SavedSchedule[]>();

  protected readonly schedules = this.loaded.value;
  protected readonly failure = this.loaded.failure;
  protected readonly isAdding = signal(false);

  constructor() {
    this.reload();
  }

  protected showCreated(): void {
    this.isAdding.set(false);
    this.reload();
  }

  private reload(): void {
    this.loaded.load(this.manageSchedules.schedules());
  }
}
