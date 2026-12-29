import { Component, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Submission } from '../../../core/ui/submission';
import { AssignmentDraft } from '../../domain/assignment';
import { Directory } from '../../domain/directory';
import { ManageAssignments } from '../../use-cases/manage-assignments';
import { EmployeeField } from '../shared/employee-field';
import { FormEnd } from '../shared/form-end';

@Component({
  selector: 'app-new-assignment-form',
  imports: [EmployeeField, FormEnd, FormsModule],
  templateUrl: './new-assignment-form.html',
})
export class NewAssignmentForm {
  private readonly manageAssignments = inject(ManageAssignments);

  readonly directory = input.required<Directory>();
  readonly saved = output();
  readonly cancelled = output();

  protected readonly submission = new Submission();
  protected readonly scheduleId = signal('');
  protected readonly isForTeam = signal(true);
  protected readonly teamId = signal('');
  protected readonly employeeId = signal('');
  protected readonly from = signal('');
  protected readonly to = signal('');

  protected save(): void {
    const request = this.manageAssignments.assign(this.draft());
    this.submission.send(request, () => this.saved.emit());
  }

  private draft(): AssignmentDraft {
    const target = this.isForTeam()
      ? { teamId: this.teamId() || undefined }
      : { employeeId: this.employeeId() || undefined };
    return {
      scheduleId: this.scheduleId(),
      ...target,
      from: this.from(),
      to: this.to() || undefined,
    };
  }
}
