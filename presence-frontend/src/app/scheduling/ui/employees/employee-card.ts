import { Component, inject, input, linkedSignal, output } from '@angular/core';
import { Submission } from '../../../core/ui/submission';
import { StaffMember, Team } from '../../domain/employee';
import { ManageEmployees } from '../../use-cases/manage-employees';
import { TeamChangeForm } from './team-change-form';

@Component({
  selector: 'app-employee-card',
  imports: [TeamChangeForm],
  templateUrl: './employee-card.html',
})
export class EmployeeCard {
  private readonly manageEmployees = inject(ManageEmployees);

  readonly member = input.required<StaffMember>();
  readonly teams = input.required<readonly Team[]>();
  readonly changed = output();
  readonly closed = output();

  protected readonly submission = new Submission();
  protected readonly isConfirming = linkedSignal({
    source: () => this.member().employee.id,
    computation: () => false,
  });

  protected deactivate(): void {
    const request = this.manageEmployees.deactivate(this.member().employee);
    this.submission.send(request, () => {
      this.isConfirming.set(false);
      this.changed.emit();
    });
  }
}
