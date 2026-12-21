import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { CurrentSession } from './core/session/current-session';
import { signInPath } from './core/session/require-session';
import { EndSession } from './core/use-cases/end-session';

@Component({
  imports: [RouterOutlet, RouterLink],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly endSession = inject(EndSession);
  private readonly router = inject(Router);

  protected readonly session = inject(CurrentSession).session;

  protected signOut(): void {
    this.endSession.signOut().subscribe(() => this.router.navigateByUrl(signInPath));
  }
}
