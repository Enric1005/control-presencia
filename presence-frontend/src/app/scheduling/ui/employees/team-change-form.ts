import { Component, inject, input, linkedSignal, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Submission } from '../../../core/ui/submission';
import { StaffMember, Team } from '../../domain/employee';
import { ManageEmployees } from '../../use-cases/manage-employees';

@Component({
  selector: 'app-team-change-form',
  imports: [FormsModule],
  templateUrl: './team-change-form.html',
  styles: `
    :host,
    form {
      display: flex;
      flex-direction: column;
      gap: 14px;
    }

    .field {
      flex: none;
    }
  `,
})
export class TeamChangeForm {
  private readonly manageEmployees = inject(ManageEmployees);

  readonly member = input.required<StaffMember>();
  readonly teams = input.required<readonly Team[]>();
  readonly changed = output();

  protected readonly submission = new Submission();
  protected readonly teamId = signal('');
  protected readonly from = linkedSignal(() => this.member().today);
  protected readonly newTeam = signal<string | null>(null);

  protected change(): void {
    const { employee } = this.member();
    const request = this.manageEmployees.changeTeam(employee, this.teamId(), this.from());
    this.submission.send(request, () => this.changed.emit());
  }

  protected createTeam(): void {
    this.submission.send(this.manageEmployees.createTeam(this.newTeam() ?? ''), (team) => {
      this.newTeam.set(null);
      this.teamId.set(team.id);
      this.changed.emit();
    });
  }
}
