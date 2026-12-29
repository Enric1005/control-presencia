import { ComponentFixture, TestBed } from '@angular/core/testing';
import { throwError } from 'rxjs';
import { clock } from '../../core/ports/clock';
import { CurrentSession } from '../../core/session/current-session';
import { sessionWith } from '../../core/testing/sessions';
import { MockPunchingService } from '../adapters/mock-punching-service';
import { punchingService } from '../ports/punching-service';
import { FollowPunching } from '../use-cases/follow-punching';
import { PunchingPage } from './punching-page';

describe('PunchingPage', () => {
  let fixture: ComponentFixture<PunchingPage>;
  let service: MockPunchingService;

  beforeEach(async () => {
    vi.useFakeTimers({ toFake: ['setInterval', 'clearInterval'] });
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        FollowPunching,
        { provide: clock, useValue: () => Date.parse('2026-12-29T07:52:00Z') },
        { provide: punchingService, useClass: MockPunchingService },
      ],
    });
    TestBed.inject(CurrentSession).start(sessionWith({}));
    service = TestBed.inject(punchingService) as MockPunchingService;
    fixture = TestBed.createComponent(PunchingPage);
    await fixture.whenStable();
  });

  afterEach(() => vi.useRealTimers());

  function text(selector: string): string {
    return fixture.nativeElement.querySelector(selector)?.textContent.trim() ?? '';
  }

  async function press(): Promise<void> {
    fixture.nativeElement.querySelector('button.punch').click();
    await fixture.whenStable();
  }

  it('shows the time, the workday and the entry button', () => {
    expect(text('.date')).toBe('martes, 29 de diciembre');
    expect(text('.time')).toBe('07:52');
    expect(text('.status')).toBe('Aún no has entrado');
    expect(text('.workday')).toBe('Hoy: 8:00 a 13:00 y 15:00 a 18:00');
    expect(text('button.punch')).toBe('Fichar entrada');
  });

  it('changes to the exit after the entry', async () => {
    await press();

    expect(text('button.punch')).toBe('Fichar salida');
    expect(text('.status')).toBe('Dentro desde las 07:52');
    expect(text('li strong')).toBe('07:52');
  });

  it('explains why a punch was refused', async () => {
    vi.spyOn(service, 'record').mockReturnValue(
      throwError(() => new Error('Hoy no tienes jornada')),
    );

    await press();

    expect(text('.refused')).toBe('Hoy no tienes jornada');
    expect(text('button.punch')).toBe('Fichar entrada');
  });

  it('warns when the server stops answering without hiding what it showed', async () => {
    vi.spyOn(service, 'punches').mockReturnValue(throwError(() => new Error('No hay conexión')));

    vi.advanceTimersByTime(60_000);
    await fixture.whenStable();

    expect(text('.failure')).toContain('Lo que ves puede no estar al día');
    expect(text('.time')).toBe('07:52');
  });
});
