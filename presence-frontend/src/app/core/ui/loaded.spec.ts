import { Subject, of, throwError } from 'rxjs';
import { Loaded } from './loaded';

describe('Loaded', () => {
  const broken = throwError(() => new Error('No hay conexión'));

  it('keeps what it showed when a later load fails', () => {
    const loaded = new Loaded<string>();
    loaded.load(of('primero'));

    loaded.load(broken);

    expect(loaded.value()).toBe('primero');
    expect(loaded.failure()).toBe('No hay conexión');
  });

  it('forgets the failure when it loads again', () => {
    const loaded = new Loaded<string>();
    loaded.load(broken);

    loaded.load(of('segundo'));

    expect(loaded.value()).toBe('segundo');
    expect(loaded.failure()).toBeNull();
  });

  it('ignores the answer of an older load', () => {
    const slow = new Subject<string>();
    const loaded = new Loaded<string>();
    loaded.load(slow);
    loaded.load(of('nuevo'));

    slow.next('viejo');

    expect(loaded.value()).toBe('nuevo');
  });
});
