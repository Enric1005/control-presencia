import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { plusDays } from '../../core/domain/calendar';
import { Employee, EmployeeDraft, Team, TeamMembership } from '../domain/employee';
import { EmployeeService } from '../ports/employee-service';

@Injectable()
export class MockEmployeeService implements EmployeeService {
  private saved: readonly Employee[] = [
    employeeWith('employee-1', '104201', 'Marta Ruiz', 'center-1'),
    employeeWith('employee-2', '104202', 'Diego Santana', 'center-1'),
    employeeWith('employee-3', '104203', 'Omar Vidal', 'center-2'),
  ];
  private savedTeams: readonly Team[] = [
    { id: 'team-1', name: 'Mañanas' },
    { id: 'team-2', name: 'Tardes' },
  ];
  private savedMemberships: readonly TeamMembership[] = [
    { employeeId: 'employee-1', teamId: 'team-1', from: '2026-01-01' },
    { employeeId: 'employee-2', teamId: 'team-2', from: '2026-01-01' },
  ];

  employees(): Observable<Employee[]> {
    return of([...this.saved]);
  }

  create({ name, centerId }: EmployeeDraft): Observable<Employee> {
    const code = String(104201 + this.saved.length);
    const employee = employeeWith(`employee-${this.saved.length + 1}`, code, name, centerId);
    this.saved = [...this.saved, employee];
    return of(employee);
  }

  deactivate(employeeId: string): Observable<void> {
    this.saved = this.saved.map((employee) =>
      employee.id === employeeId ? { ...employee, active: false } : employee,
    );
    return of(undefined);
  }

  teams(): Observable<Team[]> {
    return of([...this.savedTeams]);
  }

  createTeam(name: string): Observable<Team> {
    const team = { id: `team-${this.savedTeams.length + 1}`, name };
    this.savedTeams = [...this.savedTeams, team];
    return of(team);
  }

  memberships(): Observable<TeamMembership[]> {
    return of([...this.savedMemberships]);
  }

  changeTeam(employeeId: string, teamId: string | null, from: string): Observable<void> {
    const ended = this.savedMemberships.map((membership) =>
      membership.employeeId === employeeId && membership.to === undefined
        ? { ...membership, to: plusDays(from, -1) }
        : membership,
    );
    this.savedMemberships = teamId === null ? ended : [...ended, { employeeId, teamId, from }];
    return of(undefined);
  }
}

function employeeWith(id: string, code: string, name: string, centerId: string): Employee {
  return { id, code, name, centerId, active: true };
}
