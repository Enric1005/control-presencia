import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { interval } from 'rxjs';
import { localDateOf, localTimeOf, weekdayDate } from '../domain/calendar';
import { clock } from '../ports/clock';
import { StartSession } from '../use-cases/start-session';
import { ClockFace } from './clock-face';
import { greetingAt } from './greeting';

const tickMillis = 1000;

@Component({
  selector: 'app-sign-in-page',
  imports: [ClockFace, FormsModule],
  templateUrl: './sign-in-page.html',
  styleUrl: './sign-in-page.css',
})
export class SignInPage {
  private readonly startSession = inject(StartSession);
  private readonly router = inject(Router);
  private readonly clock = inject(clock);
  private readonly zone = Intl.DateTimeFormat().resolvedOptions().timeZone;
  private readonly now = signal(this.clock());

  protected readonly time = computed(() => localTimeOf(this.now(), this.zone));
  protected readonly date = computed(() => weekdayDate(localDateOf(this.now(), this.zone)));
  protected readonly greeting = computed(() => greetingAt(this.time()));
  protected readonly email = signal('');
  protected readonly password = signal('');
  protected readonly failure = signal<string | null>(null);

  constructor() {
    interval(tickMillis)
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.now.set(this.clock()));
  }

  protected signIn(): void {
    this.startSession.signIn({ email: this.email(), password: this.password() }).subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: (error: Error) => this.failure.set(error.message),
    });
  }
}
