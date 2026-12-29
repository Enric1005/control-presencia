import { greetingAt } from './greeting';

describe('greetingAt', () => {
  it.each([
    ['05:59', 'Buenas noches'],
    ['06:00', 'Buenos días'],
    ['11:59', 'Buenos días'],
    ['12:00', 'Buenas tardes'],
    ['19:59', 'Buenas tardes'],
    ['20:00', 'Buenas noches'],
  ])('at %s says %s', (time, greeting) => {
    expect(greetingAt(time)).toBe(greeting);
  });
});
