import { TestBed } from '@angular/core/testing';
import { sessionWith } from '../testing/sessions';
import { CurrentSession } from './current-session';

describe('CurrentSession', () => {
  beforeEach(() => localStorage.clear());

  it('remembers the session after closing the page', () => {
    TestBed.inject(CurrentSession).start(sessionWith({}));

    TestBed.resetTestingModule();

    expect(TestBed.inject(CurrentSession).session()).toEqual(sessionWith({}));
  });

  it('forgets the session when it ends', () => {
    TestBed.inject(CurrentSession).start(sessionWith({}));
    TestBed.inject(CurrentSession).end();

    TestBed.resetTestingModule();

    expect(TestBed.inject(CurrentSession).session()).toBeNull();
  });

  it('forgets an expired session', () => {
    TestBed.inject(CurrentSession).start(sessionWith({ expiresAt: '2020-01-01T00:00:00Z' }));

    TestBed.resetTestingModule();

    expect(TestBed.inject(CurrentSession).session()).toBeNull();
  });
});
