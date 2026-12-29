import { Center } from './center';
import { Employee, Team, teamName } from './employee';
import { SavedSchedule } from './schedule';

export class Directory {
  constructor(
    readonly centers: readonly Center[],
    readonly employees: readonly Employee[],
    readonly teams: readonly Team[],
    readonly schedules: readonly SavedSchedule[],
  ) {}

  get activeEmployees(): readonly Employee[] {
    return this.employees.filter((employee) => employee.active);
  }

  employeeName(id: string): string {
    return this.employees.find((employee) => employee.id === id)?.name ?? '';
  }

  teamLabel(id: string): string {
    return `Equipo ${teamName(this.teams, id) ?? ''}`;
  }

  scheduleName(id: string): string {
    return this.schedules.find((schedule) => schedule.id === id)?.name ?? '';
  }

  zoneOf(employeeId: string): string {
    const employee = this.employees.find((candidate) => candidate.id === employeeId)!;
    return this.centers.find((center) => center.id === employee.centerId)!.timeZone;
  }
}
