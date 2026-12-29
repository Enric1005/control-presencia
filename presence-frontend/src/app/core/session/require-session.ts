import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Session, canPunch, isManager } from '../domain/session';
import { CurrentSession } from './current-session';

export const signInPath = '/sign-in';
export const punchingPath = '/punching';
export const schedulingPath = '/scheduling';

export const requireEmployee: CanActivateFn = () => allow(canPunch);

export const requireManager: CanActivateFn = () => allow(isManager);

export function homePath(): string {
  const session = inject(CurrentSession).session();
  if (session === null) return signInPath;
  return canPunch(session) ? punchingPath : schedulingPath;
}

function allow(isAllowed: (session: Session) => boolean): ReturnType<CanActivateFn> {
  const session = inject(CurrentSession).session();
  if (session !== null && isAllowed(session)) return true;
  return inject(Router).createUrlTree([homePath()]);
}
