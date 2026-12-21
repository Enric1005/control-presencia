import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { StartSession } from '../use-cases/start-session';

@Component({
  selector: 'app-sign-in-page',
  imports: [FormsModule],
  templateUrl: './sign-in-page.html',
  styleUrl: './sign-in-page.css',
})
export class SignInPage {
  private readonly startSession = inject(StartSession);
  private readonly router = inject(Router);

  protected readonly email = signal('');
  protected readonly password = signal('');
  protected readonly failure = signal<string | null>(null);

  protected signIn(): void {
    this.startSession.signIn({ email: this.email(), password: this.password() }).subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: (error: Error) => this.failure.set(error.message),
    });
  }
}
