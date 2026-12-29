import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError } from 'rxjs';
import { toReadableError } from './http-errors';

type Params = Record<string, string | number>;

@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);

  get<T>(path: string, params: Params = {}): Observable<T> {
    return this.http.get<T>(`/api${path}`, { params }).pipe(catchError(toReadableError));
  }

  post<T>(path: string, body: unknown): Observable<T> {
    return this.http.post<T>(`/api${path}`, body).pipe(catchError(toReadableError));
  }

  put(path: string, body: unknown): Observable<void> {
    return this.http.put<void>(`/api${path}`, body).pipe(catchError(toReadableError));
  }

  delete(path: string): Observable<void> {
    return this.http.delete<void>(`/api${path}`).pipe(catchError(toReadableError));
  }
}
