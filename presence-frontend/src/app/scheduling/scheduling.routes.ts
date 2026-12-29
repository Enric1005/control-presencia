import { Type } from '@angular/core';
import { Routes } from '@angular/router';
import { environment } from '../../environments/environment';
import { HttpCenterService } from './adapters/http-center-service';
import { HttpEmployeeService } from './adapters/http-employee-service';
import { HttpScheduleChangeService } from './adapters/http-schedule-change-service';
import { HttpScheduleService } from './adapters/http-schedule-service';
import { MockCenterService } from './adapters/mock-center-service';
import { MockEmployeeService } from './adapters/mock-employee-service';
import { MockScheduleChangeService } from './adapters/mock-schedule-change-service';
import { MockScheduleService } from './adapters/mock-schedule-service';
import { centerService } from './ports/center-service';
import { employeeService } from './ports/employee-service';
import { scheduleChangeService } from './ports/schedule-change-service';
import { scheduleService } from './ports/schedule-service';
import { AssignmentsPage } from './ui/assignments/assignments-page';
import { CentersPage } from './ui/centers/centers-page';
import { EmployeesPage } from './ui/employees/employees-page';
import { ExceptionsPage } from './ui/exceptions/exceptions-page';
import { GuardsPage } from './ui/guards/guards-page';
import { PlansPage } from './ui/plans-page';
import { SchedulesPage } from './ui/schedules/schedules-page';
import { schedulingUseCases } from './use-cases/scheduling-use-cases';

export const schedulingRoutes: Routes = [
  {
    path: '',
    providers: [
      ...schedulingUseCases,
      { provide: centerService, useClass: chosen(HttpCenterService, MockCenterService) },
      { provide: employeeService, useClass: chosen(HttpEmployeeService, MockEmployeeService) },
      { provide: scheduleService, useClass: chosen(HttpScheduleService, MockScheduleService) },
      {
        provide: scheduleChangeService,
        useClass: chosen(HttpScheduleChangeService, MockScheduleChangeService),
      },
    ],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'centers' },
      { path: 'centers', component: CentersPage },
      { path: 'employees', component: EmployeesPage },
      {
        path: 'plans',
        component: PlansPage,
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'schedules' },
          { path: 'schedules', component: SchedulesPage },
          { path: 'assignments', component: AssignmentsPage },
          { path: 'guards', component: GuardsPage },
          { path: 'exceptions', component: ExceptionsPage },
        ],
      },
    ],
  },
];

function chosen(http: Type<unknown>, mock: Type<unknown>): Type<unknown> {
  return environment.useMocks ? mock : http;
}
