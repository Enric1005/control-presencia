import { TestBed } from '@angular/core/testing';
import { scheduleService } from '../../ports/schedule-service';
import { PageDriver, setUpScheduling } from '../../testing/scheduling-bed';
import { AssignmentsPage } from './assignments-page';

describe('AssignmentsPage', () => {
  let page: PageDriver;

  beforeEach(async () => {
    setUpScheduling();
    page = await PageDriver.open(AssignmentsPage);
  });

  it('shows who has each schedule', () => {
    expect(page.rows()).toEqual(['Equipo Mañanas Oficina 1 dic 2026 Sin fin Terminar']);
  });

  it('assigns a schedule to one employee', async () => {
    const assign = vi.spyOn(TestBed.inject(scheduleService), 'assign');
    await page.press('Asignar un horario');
    await page.write('Horario', 'schedule-1');
    await page.choose('Un empleado');
    await page.write('Empleado', 'employee-3');
    await page.write('Desde', '2027-01-04');
    await page.submit();

    expect(JSON.parse(JSON.stringify(assign.mock.calls[0][0]))).toEqual({
      scheduleId: 'schedule-1',
      employeeId: 'employee-3',
      from: '2027-01-04',
    });
    expect(page.texts('td.main')).toEqual(['Omar Vidal', 'Equipo Mañanas']);
  });

  it('ends an assignment and leaves it as finished', async () => {
    await page.press('Terminar');
    await page.write('Último día', '2026-12-28');
    await page.submit();

    expect(page.rows()).toEqual(['Equipo Mañanas Oficina 1 dic 2026 28 dic 2026 Terminada']);
  });
});
