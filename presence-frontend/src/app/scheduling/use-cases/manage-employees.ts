import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map } from 'rxjs';
import { localDateOf, plusDays } from '../../core/domain/calendar';
import { clock } from '../../core/ports/clock';
import { Center } from '../domain/center';
import {
  Employee,
  EmployeeDraft,
  StaffMember,
  Team,
  TeamMembership,
  nextChangeAfter,
  teamIdOn,
  teamName,
} from '../domain/employee';
import { centerService } from '../ports/center-service';
import { employeeService } from '../ports/employee-service';

const daysAhead = 365;

export interface Staff {
  readonly members: readonly StaffMember[];
  readonly centers: readonly Center[];
  readonly teams: readonly Team[];
}

interface Found {
  readonly employees: readonly Employee[];
  readonly centers: readonly Center[];
  readonly teams: readonly Team[];
  readonly memberships: readonly TeamMembership[];
}

@Injectable()
export class ManageEmployees {
  private readonly centers = inject(centerService);
  private readonly employees = inject(employeeService);
  private readonly now = inject(clock);

  staff(): Observable<Staff> {
    const yesterday = plusDays(localDateOf(this.now(), 'UTC'), -1);
    return forkJoin({
      employees: this.employees.employees(),
      centers: this.centers.centers(),
      teams: this.employees.teams(),
      memberships: this.employees.memberships(yesterday, plusDays(yesterday, daysAhead)),
    }).pipe(map((found) => this.staffFrom(found)));
  }

  create(draft: EmployeeDraft): Observable<Employee> {
    return this.employees.create(draft);
  }

  createTeam(name: string): Observable<Team> {
    return this.employees.createTeam(name);
  }

  changeTeam(employee: Employee, teamId: string, from: string): Observable<void> {
    return this.employees.changeTeam(employee.id, teamId || null, from);
  }

  deactivate(employee: Employee): Observable<void> {
    return this.employees.deactivate(employee.id);
  }

  private staffFrom(found: Found): Staff {
    const members = found.employees
      .map((employee) => this.memberFrom(employee, found))
      .toSorted((one, other) => one.employee.name.localeCompare(other.employee.name, 'es'));
    return { members, centers: found.centers, teams: found.teams };
  }

  private memberFrom(employee: Employee, { centers, teams, memberships }: Found): StaffMember {
    const center = centers.find((candidate) => candidate.id === employee.centerId)!;
    const today = localDateOf(this.now(), center.timeZone);
    const own = memberships.filter((membership) => membership.employeeId === employee.id);
    return {
      employee,
      center: center.name,
      team: teamName(teams, teamIdOn(own, today)),
      nextChange: nextChangeAfter(own, teams, today),
      today,
    };
  }
}
