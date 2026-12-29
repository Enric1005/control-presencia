import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { HttpPunchingService } from './http-punching-service';

describe('HttpPunchingService', () => {
  let service: HttpPunchingService;
  let server: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [HttpPunchingService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(HttpPunchingService);
    server = TestBed.inject(HttpTestingController);
  });

  afterEach(() => server.verify());

  it('finds the zone through the center of the employee', async () => {
    const zone = firstValueFrom(service.zoneOf('employee-1'));

    server.expectOne('/api/employees/employee-1').flush({ centerId: 'center-1' });
    server.expectOne('/api/centers/center-1').flush({ timeZone: 'Atlantic/Canary' });

    expect(await zone).toBe('Atlantic/Canary');
  });

  it('asks for the workdays and the punches between two dates', async () => {
    const workdays = firstValueFrom(service.workdays('employee-1', '2026-12-28', '2026-12-30'));
    const punches = firstValueFrom(service.punches('employee-1', '2026-12-28', '2026-12-30'));

    const query = '?employeeId=employee-1&from=2026-12-28&to=2026-12-30';
    server.expectOne(`/api/workdays${query}`).flush([]);
    server.expectOne(`/api/punches${query}`).flush([]);

    expect(await workdays).toEqual([]);
    expect(await punches).toEqual([]);
  });

  it('records a punch', async () => {
    const punch = firstValueFrom(service.record('IN'));

    const request = server.expectOne('/api/punches');
    expect(request.request.body).toEqual({ type: 'IN' });
    request.flush({ id: 'punch-1' });

    expect(await punch).toEqual({ id: 'punch-1' });
  });
});
