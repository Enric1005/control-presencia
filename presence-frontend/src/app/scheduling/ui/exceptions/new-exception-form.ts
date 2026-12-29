import { Component, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Submission } from '../../../core/ui/submission';
import { Directory } from '../../domain/directory';
import { TimeSlot } from '../../domain/schedule';
import { ManageExceptions } from '../../use-cases/manage-exceptions';
import { EmployeeField } from '../shared/employee-field';
import { FormEnd } from '../shared/form-end';
import { SlotsEditor } from '../shared/slots-editor';

@Component({
  selector: 'app-new-exception-form',
  imports: [EmployeeField, FormEnd, FormsModule, SlotsEditor],
  templateUrl: './new-exception-form.html',
})
export class NewExceptionForm {
  private readonly manageExceptions = inject(ManageExceptions);

  readonly directory = input.required<Directory>();
  readonly saved = output();
  readonly cancelled = output();

  protected readonly submission = new Submission();
  protected readonly employeeId = signal('');
  protected readonly from = signal('');
  protected readonly to = signal('');
  protected readonly reason = signal('');
  protected readonly isDayOff = signal(true);
  protected readonly slots = signal<readonly TimeSlot[]>([{ start: '', end: '' }]);

  protected save(): void {
    const draft = {
      employeeId: this.employeeId(),
      from: this.from(),
      to: this.to(),
      reason: this.reason(),
      slots: this.isDayOff() ? undefined : this.slots(),
    };
    this.submission.send(this.manageExceptions.create(draft), () => this.saved.emit());
  }
}
