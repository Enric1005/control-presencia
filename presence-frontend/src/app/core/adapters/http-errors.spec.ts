import { HttpErrorResponse } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { toReadableError, unreachableServerReason } from './http-errors';

describe('toReadableError', () => {
  function reasonFor(status: number, error: unknown): Promise<never> {
    return firstValueFrom(toReadableError(new HttpErrorResponse({ status, error })));
  }

  it('shows the sentence of the server', async () => {
    await expect(reasonFor(409, 'Ya has fichado la entrada')).rejects.toThrow(
      'Ya has fichado la entrada',
    );
    await expect(reasonFor(503, 'Inténtalo en unos minutos')).rejects.toThrow(
      'Inténtalo en unos minutos',
    );
  });

  it('hides the technical text of an unexpected error', async () => {
    await expect(reasonFor(500, 'Server Error')).rejects.toThrow(unreachableServerReason);
  });

  it('explains that the server did not answer', async () => {
    await expect(reasonFor(0, new ProgressEvent('error'))).rejects.toThrow(unreachableServerReason);
  });
});
