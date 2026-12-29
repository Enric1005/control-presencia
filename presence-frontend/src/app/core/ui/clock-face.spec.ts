import { TestBed } from '@angular/core/testing';
import { ClockFace } from './clock-face';

describe('ClockFace', () => {
  async function anglesAt(time: string): Promise<(string | null)[]> {
    const fixture = TestBed.createComponent(ClockFace);
    fixture.componentRef.setInput('time', time);
    await fixture.whenStable();
    return ['.hour', '.minute'].map((hand) =>
      fixture.nativeElement.querySelector(hand).getAttribute('transform'),
    );
  }

  it('points both hands to the time', async () => {
    expect(await anglesAt('00:00')).toEqual(['rotate(0)', 'rotate(0)']);
    expect(await anglesAt('15:30')).toEqual(['rotate(105)', 'rotate(180)']);
  });
});
