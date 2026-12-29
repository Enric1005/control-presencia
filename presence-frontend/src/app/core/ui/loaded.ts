import { signal } from '@angular/core';
import { Observable, Subscription } from 'rxjs';

export class Loaded<T> {
  private readonly current = signal<T | null>(null);
  private readonly reason = signal<string | null>(null);
  private request = Subscription.EMPTY;

  readonly value = this.current.asReadonly();
  readonly failure = this.reason.asReadonly();

  load(source: Observable<T>): void {
    this.request.unsubscribe();
    this.request = source.subscribe({
      next: (value) => this.show(value),
      error: (error: Error) => this.reason.set(error.message),
    });
  }

  clear(): void {
    this.request.unsubscribe();
    this.current.set(null);
    this.reason.set(null);
  }

  private show(value: T): void {
    this.current.set(value);
    this.reason.set(null);
  }
}
