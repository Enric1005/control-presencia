import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Api } from '../../core/adapters/api';
import { Center, CenterDraft, Holiday } from '../domain/center';
import { CenterService } from '../ports/center-service';

@Injectable()
export class HttpCenterService implements CenterService {
  private readonly api = inject(Api);

  centers(): Observable<Center[]> {
    return this.api.get('/centers');
  }

  create(draft: CenterDraft): Observable<Center> {
    return this.api.post('/centers', draft);
  }

  holidays(centerId: string, year: number): Observable<Holiday[]> {
    return this.api.get(`/centers/${centerId}/holidays`, { year });
  }

  addHoliday(centerId: string, holiday: Holiday): Observable<Holiday> {
    return this.api.post(`/centers/${centerId}/holidays`, holiday);
  }

  removeHoliday(centerId: string, date: string): Observable<void> {
    return this.api.delete(`/centers/${centerId}/holidays/${date}`);
  }
}
