import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map } from 'rxjs';
import { Directory } from '../domain/directory';
import { centerService } from '../ports/center-service';
import { employeeService } from '../ports/employee-service';
import { scheduleService } from '../ports/schedule-service';

@Injectable()
export class LoadDirectory {
  private readonly centers = inject(centerService);
  private readonly employees = inject(employeeService);
  private readonly schedules = inject(scheduleService);

  directory(): Observable<Directory> {
    return forkJoin([
      this.centers.centers(),
      this.employees.employees(),
      this.employees.teams(),
      this.schedules.schedules(),
    ]).pipe(map((found) => new Directory(...found)));
  }
}
