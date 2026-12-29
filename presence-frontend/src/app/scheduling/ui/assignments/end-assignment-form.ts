import { Component, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Submission } from '../../../core/ui/submission';
import { AssignmentRow, ManageAssignments } from '../../use-cases/manage-assignments';
import { FormEnd } from '../shared/form-end';

@Component({
  selector: 'app-end-assignment-form',
  imports: [FormEnd, FormsModule],
  template: `
    <form class="panel" (ngSubmit)="save()">
      <h2>Terminar asignación</h2>
      <p>{{ row().schedule }}, {{ row().target }}</p>
      <label class="field">
        Último día con este horario
        <input
          name="lastDay"
          type="date"
          [min]="row().assignment.from"
          [max]="row().assignment.to ?? ''"
          [(ngModel)]="lastDay"
        />
      </label>
      <app-form-end
        action="Terminar"
        [failure]="submission.failure()"
        [isSending]="submission.isSending()"
        (cancelled)="cancelled.emit()"
      />
    </form>
  `,
})
export class EndAssignmentForm {
  private readonly manageAssignments = inject(ManageAssignments);

  readonly row = input.required<AssignmentRow>();
  readonly saved = output();
  readonly cancelled = output();

  protected readonly submission = new Submission();
  protected readonly lastDay = signal('');

  protected save(): void {
    const request = this.manageAssignments.end(this.row().assignment, this.lastDay());
    this.submission.send(request, () => this.saved.emit());
  }
}
