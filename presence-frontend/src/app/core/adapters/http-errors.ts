import { HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';

export const unreachableServerReason =
  'No se puede conectar con el servidor. Inténtalo de nuevo en un momento.';

const firstServerErrorStatus = 500;
const unavailableStatus = 503;

export function toReadableError(response: HttpErrorResponse): Observable<never> {
  return throwError(() => new Error(reasonOf(response)));
}

function reasonOf(response: HttpErrorResponse): string {
  if (
    typeof response.error === 'string' &&
    response.error.length > 0 &&
    isExplained(response.status)
  )
    return response.error;
  return unreachableServerReason;
}

function isExplained(status: number): boolean {
  return status < firstServerErrorStatus || status === unavailableStatus;
}
