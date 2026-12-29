import { Routes } from '@angular/router';
import { homePath, requireEmployee, requireManager } from './core/session/require-session';
import { SignInPage } from './core/ui/sign-in-page';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: homePath },
  { path: 'sign-in', component: SignInPage },
  {
    path: 'punching',
    canActivate: [requireEmployee],
    loadChildren: () =>
      import('./punching/punching.routes').then((module) => module.punchingRoutes),
  },
  {
    path: 'scheduling',
    canActivate: [requireManager],
    loadChildren: () =>
      import('./scheduling/scheduling.routes').then((module) => module.schedulingRoutes),
  },
  { path: '**', redirectTo: '' },
];
