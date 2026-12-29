import { Component, inject, signal } from '@angular/core';
import { Icon } from '../../../core/ui/icon';
import { Loaded } from '../../../core/ui/loaded';
import {
  AssignmentBoard,
  AssignmentRow,
  ManageAssignments,
} from '../../use-cases/manage-assignments';
import { EndAssignmentForm } from './end-assignment-form';
import { NewAssignmentForm } from './new-assignment-form';

@Component({
  selector: 'app-assignments-page',
  imports: [EndAssignmentForm, Icon, NewAssignmentForm],
  templateUrl: './assignments-page.html',
})
export class AssignmentsPage {
  private readonly manageAssignments = inject(ManageAssignments);
  private readonly loaded = new Loaded<AssignmentBoard>();

  protected readonly board = this.loaded.value;
  protected readonly failure = this.loaded.failure;
  protected readonly isAdding = signal(false);
  protected readonly ending = signal<AssignmentRow | null>(null);

  constructor() {
    this.reload();
  }

  protected add(): void {
    this.ending.set(null);
    this.isAdding.set(true);
  }

  protected end(row: AssignmentRow): void {
    this.isAdding.set(false);
    this.ending.set(row);
  }

  protected close(): void {
    this.isAdding.set(false);
    this.ending.set(null);
  }

  protected showSaved(): void {
    this.close();
    this.reload();
  }

  private reload(): void {
    this.loaded.load(this.manageAssignments.board());
  }
}
