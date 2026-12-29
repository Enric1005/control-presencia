import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { CurrentSession } from './core/session/current-session';
import { signInPath } from './core/session/require-session';
import { Icon } from './core/ui/icon';
import { menuFor } from './core/ui/menu';
import { EndSession } from './core/use-cases/end-session';

@Component({
  imports: [Icon, RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly endSession = inject(EndSession);
  private readonly router = inject(Router);

  protected readonly session = inject(CurrentSession).session;
  protected readonly menu = computed(() => {
    const session = this.session();
    return session === null ? [] : menuFor(session);
  });

  protected signOut(): void {
    this.endSession.signOut().subscribe(() => this.router.navigateByUrl(signInPath));
  }
}
