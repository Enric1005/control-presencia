import { Routes } from '@angular/router';
import { requireSession } from './core/session/require-session';
import { HomePage } from './core/ui/home-page';
import { SignInPage } from './core/ui/sign-in-page';

export const routes: Routes = [
  { path: '', component: HomePage, canActivate: [requireSession] },
  { path: 'sign-in', component: SignInPage },
  { path: '**', redirectTo: '' },
];
