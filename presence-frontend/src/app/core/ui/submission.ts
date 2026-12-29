import { signal } from '@angular/core';
import { Observable, finalize } from 'rxjs';

export class Submission {
  private readonly reason = signal<string | null>(null);
  private readonly sending = signal(false);

  readonly failure = this.reason.asReadonly();
  readonly isSending = this.sending.asReadonly();

  send<T>(request: Observable<T>, whenDone: (answer: T) => void): void {
    if (this.sending()) return;
    this.reason.set(null);
    this.sending.set(true);
    request.pipe(finalize(() => this.sending.set(false))).subscribe({
      next: whenDone,
      error: (error: Error) => this.reason.set(error.message),
    });
  }
}
