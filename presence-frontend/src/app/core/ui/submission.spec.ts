import { Subject, of, throwError } from 'rxjs';
import { Submission } from './submission';

describe('Submission', () => {
  it('sends only once while the answer has not arrived', () => {
    const answer = new Subject<string>();
    const done = vi.fn();
    const submission = new Submission();

    submission.send(answer, done);
    submission.send(of('otra'), done);

    expect(submission.isSending()).toBe(true);
    answer.next('primera');
    answer.complete();
    expect(done.mock.calls).toEqual([['primera']]);
    expect(submission.isSending()).toBe(false);
  });

  it('says why it failed and lets try again', () => {
    const done = vi.fn();
    const submission = new Submission();
    submission.send(
      throwError(() => new Error('Ese día ya es festivo')),
      done,
    );
    expect(submission.failure()).toBe('Ese día ya es festivo');
    expect(submission.isSending()).toBe(false);

    submission.send(of('bien'), done);

    expect(submission.failure()).toBeNull();
    expect(done).toHaveBeenCalledWith('bien');
  });
});
