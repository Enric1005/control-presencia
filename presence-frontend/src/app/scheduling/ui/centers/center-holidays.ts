import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { longDate } from '../../../core/domain/calendar';
import { Loaded } from '../../../core/ui/loaded';
import { Submission } from '../../../core/ui/submission';
import { Center, Holiday } from '../../domain/center';
import { ManageCenters } from '../../use-cases/manage-centers';

@Component({
  selector: 'app-center-holidays',
  imports: [FormsModule],
  templateUrl: './center-holidays.html',
  styleUrl: './center-holidays.css',
})
export class CenterHolidays {
  private readonly manageCenters = inject(ManageCenters);
  private readonly loaded = new Loaded<Holiday[]>();

  readonly center = input.required<Center>();
  readonly description = input.required<string>();

  protected readonly submission = new Submission();
  protected readonly holidays = this.loaded.value;
  protected readonly failure = computed(() => this.submission.failure() ?? this.loaded.failure());
  protected readonly date = signal('');
  protected readonly name = signal('');
  protected readonly firstDay = computed(() => this.manageCenters.todayAt(this.center()));
  protected readonly lastDay = computed(() => this.manageCenters.lastDayAt(this.center()));
  protected readonly longDate = longDate;

  constructor() {
    effect(() => {
      this.center();
      untracked(() => this.showCenter());
    });
  }

  protected add(): void {
    const holiday = { date: this.date(), name: this.name() };
    this.submission.send(this.manageCenters.addHoliday(this.center(), holiday), () => {
      this.date.set('');
      this.name.set('');
      this.reload();
    });
  }

  protected remove(holiday: Holiday): void {
    this.submission.send(this.manageCenters.removeHoliday(this.center(), holiday), () =>
      this.reload(),
    );
  }

  private showCenter(): void {
    this.loaded.clear();
    this.reload();
  }

  private reload(): void {
    this.loaded.load(this.manageCenters.nextHolidays(this.center()));
  }
}
