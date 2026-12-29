import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Observable, firstValueFrom } from 'rxjs';
import { Schedule } from '../domain/schedule';
import { HttpCenterService } from './http-center-service';
import { HttpEmployeeService } from './http-employee-service';
import { HttpScheduleChangeService } from './http-schedule-change-service';
import { HttpScheduleService } from './http-schedule-service';

const center = { name: 'Tienda Centro', timeZone: 'Atlantic/Canary', closingTime: null };
const holiday = { date: '2027-01-06', name: 'Reyes' };
const employee = {
  name: 'Pablo Herrera',
  centerId: 'center-1',
  email: 'pablo@example.com',
  password: 'ejemplo1234',
};
const schedule: Schedule = {
  type: 'ROTATING',
  cycle: [{ start: '07:00', end: '15:00' }, null],
  worksOnHolidays: true,
};
const assignment = { scheduleId: 'schedule-1', teamId: 'team-1', from: '2027-01-04' };
const guard = {
  employeeId: 'employee-1',
  startsAt: '2027-01-02T09:00:00Z',
  endsAt: '2027-01-03T09:00:00Z',
};
const exception = {
  employeeId: 'employee-1',
  from: '2027-01-04',
  to: '2027-01-08',
  reason: 'Vacaciones',
};

type Call = [string, string, unknown, () => Observable<unknown>];

describe('services over HTTP', () => {
  let server: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        HttpCenterService,
        HttpEmployeeService,
        HttpScheduleService,
        HttpScheduleChangeService,
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });
    server = TestBed.inject(HttpTestingController);
  });

  afterEach(() => server.verify());

  const centers = () => TestBed.inject(HttpCenterService);
  const employees = () => TestBed.inject(HttpEmployeeService);
  const schedules = () => TestBed.inject(HttpScheduleService);
  const changes = () => TestBed.inject(HttpScheduleChangeService);

  const calls: Call[] = [
    ['GET', '/centers', null, () => centers().centers()],
    ['POST', '/centers', center, () => centers().create(center)],
    ['GET', '/centers/c1/holidays?year=2027', null, () => centers().holidays('c1', 2027)],
    ['POST', '/centers/c1/holidays', holiday, () => centers().addHoliday('c1', holiday)],
    [
      'DELETE',
      '/centers/c1/holidays/2027-01-06',
      null,
      () => centers().removeHoliday('c1', '2027-01-06'),
    ],
    ['GET', '/employees', null, () => employees().employees()],
    ['POST', '/employees', employee, () => employees().create(employee)],
    ['POST', '/employees/e1/deactivation', {}, () => employees().deactivate('e1')],
    ['GET', '/teams', null, () => employees().teams()],
    ['POST', '/teams', { name: 'Tardes' }, () => employees().createTeam('Tardes')],
    [
      'GET',
      '/teams/memberships?from=2027-01-01&to=2027-12-31',
      null,
      () => employees().memberships('2027-01-01', '2027-12-31'),
    ],
    [
      'PUT',
      '/employees/e1/team',
      { teamId: 't1', from: '2027-01-04' },
      () => employees().changeTeam('e1', 't1', '2027-01-04'),
    ],
    [
      'PUT',
      '/employees/e1/team',
      { from: '2027-01-04' },
      () => employees().changeTeam('e1', null, '2027-01-04'),
    ],
    ['GET', '/schedules', null, () => schedules().schedules()],
    [
      'POST',
      '/schedules',
      { name: 'Urgencias', schedule },
      () => schedules().create('Urgencias', schedule),
    ],
    ['GET', '/assignments', null, () => schedules().assignments()],
    ['POST', '/assignments', assignment, () => schedules().assign(assignment)],
    [
      'POST',
      '/assignments/a1/end',
      { to: '2027-01-31' },
      () => schedules().endAssignment('a1', '2027-01-31'),
    ],
    ['GET', '/guards', null, () => changes().guards()],
    ['POST', '/guards', guard, () => changes().createGuard(guard)],
    ['DELETE', '/guards/g1', null, () => changes().removeGuard('g1')],
    ['GET', '/exceptions', null, () => changes().exceptions()],
    ['POST', '/exceptions', exception, () => changes().createException(exception)],
    ['DELETE', '/exceptions/x1', null, () => changes().removeException('x1')],
  ];

  it.each(calls)('%s %s', async (method, path, body, send) => {
    const answer = firstValueFrom(send());

    const request = server.expectOne(`/api${path}`);
    expect(request.request.method).toBe(method);
    expect(request.request.body).toEqual(body);
    request.flush({ id: 'saved' });

    expect(await answer).toEqual({ id: 'saved' });
  });
});
