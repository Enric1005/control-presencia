import { Component, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Submission } from '../../../core/ui/submission';
import { Directory } from '../../domain/directory';
import { ManageGuards } from '../../use-cases/manage-guards';
import { EmployeeField } from '../shared/employee-field';
import { FormEnd } from '../shared/form-end';

@Component({
  selector: 'app-new-guard-form',
  imports: [EmployeeField, FormEnd, FormsModule],
  templateUrl: './new-guard-form.html',
})
export class NewGuardForm {
  private readonly manageGuards = inject(ManageGuards);

  readonly directory = input.required<Directory>();
  readonly saved = output();
  readonly cancelled = output();

  protected readonly submission = new Submission();
  protected readonly employeeId = signal('');
  protected readonly startDate = signal('');
  protected readonly startTime = signal('');
  protected readonly endDate = signal('');
  protected readonly endTime = signal('');

  protected save(): void {
    const times = {
      employeeId: this.employeeId(),
      startDate: this.startDate(),
      startTime: this.startTime(),
      endDate: this.endDate(),
      endTime: this.endTime(),
    };
    const request = this.manageGuards.create(times, this.directory());
    this.submission.send(request, () => this.saved.emit());
  }
}
