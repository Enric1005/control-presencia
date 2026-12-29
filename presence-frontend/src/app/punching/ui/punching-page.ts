import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { interval } from 'rxjs';
import { clock } from '../../core/ports/clock';
import { CurrentSession } from '../../core/session/current-session';
import { Icon } from '../../core/ui/icon';
import { Loaded } from '../../core/ui/loaded';
import { Submission } from '../../core/ui/submission';
import { PunchingRecord } from '../domain/punch';
import { PunchingDay } from '../domain/punching-day';
import { FollowPunching } from '../use-cases/follow-punching';
import { HourLine } from './hour-line';
import { punchingViewOf } from './punching-view';

const tickMillis = 1000;
const refreshMillis = 60 * 1000;

@Component({
  selector: 'app-punching-page',
  imports: [HourLine, Icon],
  templateUrl: './punching-page.html',
  styleUrl: './punching-page.css',
})
export class PunchingPage {
  private readonly punching = inject(FollowPunching);
  private readonly clock = inject(clock);
  private readonly session = inject(CurrentSession).session;
  private readonly now = signal(this.clock());
  private readonly loaded = new Loaded<PunchingRecord>();
  private readonly submission = new Submission();

  protected readonly record = this.loaded.value;
  protected readonly loadFailure = this.loaded.failure;
  protected readonly punchFailure = this.submission.failure;
  protected readonly isSending = this.submission.isSending;
  protected readonly view = computed(() => {
    const record = this.record();
    return record === null
      ? null
      : punchingViewOf(new PunchingDay(record, this.now()), record.zone);
  });

  constructor() {
    const destroyed = inject(DestroyRef);
    this.refresh();
    interval(tickMillis)
      .pipe(takeUntilDestroyed(destroyed))
      .subscribe(() => this.now.set(this.clock()));
    interval(refreshMillis)
      .pipe(takeUntilDestroyed(destroyed))
      .subscribe(() => this.refresh());
  }

  protected punch(day: PunchingDay): void {
    this.submission.send(this.punching.punch(day.nextType), () => this.refresh());
  }

  private refresh(): void {
    const employeeId = this.session()?.employeeId;
    if (employeeId) this.loaded.load(this.punching.recordOf(employeeId));
  }
}
