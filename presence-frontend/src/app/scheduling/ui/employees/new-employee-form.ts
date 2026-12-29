import { Component, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Submission } from '../../../core/ui/submission';
import { Center } from '../../domain/center';
import { Employee } from '../../domain/employee';
import { ManageEmployees } from '../../use-cases/manage-employees';
import { FormEnd } from '../shared/form-end';

@Component({
  selector: 'app-new-employee-form',
  imports: [FormEnd, FormsModule],
  templateUrl: './new-employee-form.html',
})
export class NewEmployeeForm {
  private readonly manageEmployees = inject(ManageEmployees);

  readonly centers = input.required<readonly Center[]>();
  readonly saved = output<Employee>();
  readonly cancelled = output();

  protected readonly submission = new Submission();
  protected readonly name = signal('');
  protected readonly email = signal('');
  protected readonly password = signal('');
  protected readonly centerId = signal('');

  protected save(): void {
    const draft = {
      name: this.name(),
      email: this.email(),
      password: this.password(),
      centerId: this.centerId(),
    };
    this.submission.send(this.manageEmployees.create(draft), (employee) =>
      this.saved.emit(employee),
    );
  }
}
