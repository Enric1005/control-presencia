import { InjectionToken } from '@angular/core';
import { Observable } from 'rxjs';
import { Employee, EmployeeDraft, Team, TeamMembership } from '../domain/employee';

export interface EmployeeService {
  employees(): Observable<Employee[]>;
  create(draft: EmployeeDraft): Observable<Employee>;
  deactivate(employeeId: string): Observable<void>;
  teams(): Observable<Team[]>;
  createTeam(name: string): Observable<Team>;
  memberships(from: string, to: string): Observable<TeamMembership[]>;
  changeTeam(employeeId: string, teamId: string | null, from: string): Observable<void>;
}

export const employeeService = new InjectionToken<EmployeeService>('EmployeeService');
