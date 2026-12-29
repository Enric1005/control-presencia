import { Component, inject, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Submission } from '../../../core/ui/submission';
import { Center, zones } from '../../domain/center';
import { ManageCenters } from '../../use-cases/manage-centers';
import { FormEnd } from '../shared/form-end';

@Component({
  selector: 'app-new-center-form',
  imports: [FormEnd, FormsModule],
  templateUrl: './new-center-form.html',
})
export class NewCenterForm {
  private readonly manageCenters = inject(ManageCenters);

  readonly saved = output<Center>();
  readonly cancelled = output();

  protected readonly zones = zones;
  protected readonly submission = new Submission();
  protected readonly name = signal('');
  protected readonly timeZone = signal(zones[0].id);
  protected readonly closingTime = signal('');

  protected save(): void {
    const draft = {
      name: this.name(),
      timeZone: this.timeZone(),
      closingTime: this.closingTime(),
    };
    this.submission.send(this.manageCenters.create(draft), (center) => this.saved.emit(center));
  }
}
