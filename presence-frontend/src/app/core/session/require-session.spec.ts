import { TestBed } from '@angular/core/testing';
import {
  ActivatedRouteSnapshot,
  CanActivateFn,
  Router,
  RouterStateSnapshot,
  UrlTree,
} from '@angular/router';
import { sessionWith } from '../testing/sessions';
import { CurrentSession } from './current-session';
import { homePath, requireEmployee, requireManager } from './require-session';

describe('requireSession', () => {
  beforeEach(() => localStorage.clear());

  function answerOf(guard: CanActivateFn): unknown {
    const answer = TestBed.runInInjectionContext(() =>
      guard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot),
    );
    if (answer === true) return true;
    return TestBed.inject(Router).serializeUrl(answer as UrlTree);
  }

  function home(): string {
    return TestBed.runInInjectionContext(homePath);
  }

  it('sends to the sign in page whoever has no session', () => {
    expect(answerOf(requireEmployee)).toBe('/sign-in');
    expect(answerOf(requireManager)).toBe('/sign-in');
    expect(home()).toBe('/sign-in');
  });

  it('lets an employee punch but not manage', () => {
    TestBed.inject(CurrentSession).start(sessionWith({}));

    expect(answerOf(requireEmployee)).toBe(true);
    expect(answerOf(requireManager)).toBe('/punching');
    expect(home()).toBe('/punching');
  });

  it('lets a manager without an employee manage but not punch', () => {
    TestBed.inject(CurrentSession).start(sessionWith({ role: 'MANAGER', employeeId: null }));

    expect(answerOf(requireManager)).toBe(true);
    expect(answerOf(requireEmployee)).toBe('/scheduling');
    expect(home()).toBe('/scheduling');
  });

  it('lets a manager who is also an employee do both', () => {
    TestBed.inject(CurrentSession).start(sessionWith({ role: 'MANAGER' }));

    expect(answerOf(requireManager)).toBe(true);
    expect(answerOf(requireEmployee)).toBe(true);
  });
});
