import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Icon } from '../../../core/ui/icon';
import { Loaded } from '../../../core/ui/loaded';
import { Center, zoneNameOf } from '../../domain/center';
import { ManageCenters } from '../../use-cases/manage-centers';
import { CenterHolidays } from './center-holidays';
import { NewCenterForm } from './new-center-form';

@Component({
  selector: 'app-centers-page',
  imports: [CenterHolidays, FormsModule, Icon, NewCenterForm],
  templateUrl: './centers-page.html',
  styleUrl: './centers-page.css',
})
export class CentersPage {
  private readonly manageCenters = inject(ManageCenters);
  private readonly loaded = new Loaded<Center[]>();

  protected readonly centers = this.loaded.value;
  protected readonly failure = this.loaded.failure;
  protected readonly selectedId = signal<string | null>(null);
  protected readonly isAdding = signal(false);
  protected readonly selected = computed(() => {
    const centers = this.centers() ?? [];
    return centers.find((center) => center.id === this.selectedId()) ?? centers[0] ?? null;
  });

  constructor() {
    this.reload();
  }

  protected descriptionOf(center: Center): string {
    const closing = center.closingTime ? `Cierra a las ${center.closingTime}` : 'No cierra';
    return `Hora de ${zoneNameOf(center)}. ${closing}`;
  }

  protected showCreated(center: Center): void {
    this.isAdding.set(false);
    this.selectedId.set(center.id);
    this.reload();
  }

  private reload(): void {
    this.loaded.load(this.manageCenters.centers());
  }
}
