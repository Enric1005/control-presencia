import { Component, computed, inject, signal } from '@angular/core';
import { Icon } from '../../../core/ui/icon';
import { Loaded } from '../../../core/ui/loaded';
import { Submission } from '../../../core/ui/submission';
import { Guard } from '../../domain/schedule-change';
import { GuardBoard, ManageGuards } from '../../use-cases/manage-guards';
import { NewGuardForm } from './new-guard-form';

@Component({
  selector: 'app-guards-page',
  imports: [Icon, NewGuardForm],
  templateUrl: './guards-page.html',
})
export class GuardsPage {
  private readonly manageGuards = inject(ManageGuards);
  private readonly loaded = new Loaded<GuardBoard>();
  private readonly removal = new Submission();

  protected readonly board = this.loaded.value;
  protected readonly failure = computed(() => this.removal.failure() ?? this.loaded.failure());
  protected readonly isAdding = signal(false);

  constructor() {
    this.reload();
  }

  protected remove(guard: Guard): void {
    this.removal.send(this.manageGuards.remove(guard), () => this.reload());
  }

  protected showCreated(): void {
    this.isAdding.set(false);
    this.reload();
  }

  private reload(): void {
    this.loaded.load(this.manageGuards.board());
  }
}
