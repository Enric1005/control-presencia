import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Api } from '../../core/adapters/api';
import { Employee, EmployeeDraft, Team, TeamMembership } from '../domain/employee';
import { EmployeeService } from '../ports/employee-service';

@Injectable()
export class HttpEmployeeService implements EmployeeService {
  private readonly api = inject(Api);

  employees(): Observable<Employee[]> {
    return this.api.get('/employees');
  }

  create(draft: EmployeeDraft): Observable<Employee> {
    return this.api.post('/employees', draft);
  }

  deactivate(employeeId: string): Observable<void> {
    return this.api.post(`/employees/${employeeId}/deactivation`, {});
  }

  teams(): Observable<Team[]> {
    return this.api.get('/teams');
  }

  createTeam(name: string): Observable<Team> {
    return this.api.post('/teams', { name });
  }

  memberships(from: string, to: string): Observable<TeamMembership[]> {
    return this.api.get('/teams/memberships', { from, to });
  }

  changeTeam(employeeId: string, teamId: string | null, from: string): Observable<void> {
    return this.api.put(
      `/employees/${employeeId}/team`,
      teamId === null ? { from } : { teamId, from },
    );
  }
}
