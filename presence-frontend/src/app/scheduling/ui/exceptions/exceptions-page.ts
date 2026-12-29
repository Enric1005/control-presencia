import { Component, computed, inject, signal } from '@angular/core';
import { Icon } from '../../../core/ui/icon';
import { Loaded } from '../../../core/ui/loaded';
import { Submission } from '../../../core/ui/submission';
import { ScheduleException } from '../../domain/schedule-change';
import { ExceptionBoard, ManageExceptions } from '../../use-cases/manage-exceptions';
import { NewExceptionForm } from './new-exception-form';

@Component({
  selector: 'app-exceptions-page',
  imports: [Icon, NewExceptionForm],
  templateUrl: './exceptions-page.html',
})
export class ExceptionsPage {
  private readonly manageExceptions = inject(ManageExceptions);
  private readonly loaded = new Loaded<ExceptionBoard>();
  private readonly removal = new Submission();

  protected readonly board = this.loaded.value;
  protected readonly failure = computed(() => this.removal.failure() ?? this.loaded.failure());
  protected readonly isAdding = signal(false);

  constructor() {
    this.reload();
  }

  protected remove(exception: ScheduleException): void {
    this.removal.send(this.manageExceptions.remove(exception), () => this.reload());
  }

  protected showCreated(): void {
    this.isAdding.set(false);
    this.reload();
  }

  private reload(): void {
    this.loaded.load(this.manageExceptions.board());
  }
}
