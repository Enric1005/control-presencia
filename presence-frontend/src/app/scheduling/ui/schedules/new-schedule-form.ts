import { NgComponentOutlet } from '@angular/common';
import { Component, inject, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Submission } from '../../../core/ui/submission';
import { ManageSchedules } from '../../use-cases/manage-schedules';
import { FormEnd } from '../shared/form-end';
import { scheduleKinds } from './schedule-kinds';

@Component({
  selector: 'app-new-schedule-form',
  imports: [FormEnd, FormsModule, NgComponentOutlet],
  templateUrl: './new-schedule-form.html',
  styleUrl: './new-schedule-form.css',
})
export class NewScheduleForm {
  private readonly manageSchedules = inject(ManageSchedules);

  readonly saved = output();
  readonly cancelled = output();

  protected readonly kinds = scheduleKinds();
  protected readonly kind = signal(this.kinds[0]);
  protected readonly submission = new Submission();
  protected readonly name = signal('');
  protected readonly worksOnHolidays = signal(false);

  protected save(): void {
    const draft = { ...this.kind().draft(), worksOnHolidays: this.worksOnHolidays() };
    this.submission.send(this.manageSchedules.create(this.name(), draft), () => this.saved.emit());
  }
}
