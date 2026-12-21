import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree } from '@angular/router';
import { sessionWith } from '../testing/sessions';
import { CurrentSession } from './current-session';
import { requireSession } from './require-session';

describe('requireSession', () => {
  beforeEach(() => localStorage.clear());

  function allowed(): unknown {
    return TestBed.runInInjectionContext(() =>
      requireSession({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot),
    );
  }

  it('sends to the sign in page whoever has no session', () => {
    expect(TestBed.inject(Router).serializeUrl(allowed() as UrlTree)).toBe('/sign-in');
  });

  it('lets in whoever has a session', () => {
    TestBed.inject(CurrentSession).start(sessionWith({}));

    expect(allowed()).toBe(true);
  });
});
