import { TestBed } from '@angular/core/testing';
import { scheduleChangeService } from '../../ports/schedule-change-service';
import { PageDriver, setUpScheduling } from '../../testing/scheduling-bed';
import { missingGuardReason } from '../../use-cases/manage-guards';
import { GuardsPage } from './guards-page';

describe('GuardsPage', () => {
  let page: PageDriver;

  beforeEach(async () => {
    setUpScheduling();
    page = await PageDriver.open(GuardsPage);
    await page.press('Añadir guardia');
  });

  it('asks for everything before sending', async () => {
    await page.press('Guardar');

    expect(page.texts('.failure')).toEqual([missingGuardReason]);
  });

  it('saves the hours of the center as instants', async () => {
    const create = vi.spyOn(TestBed.inject(scheduleChangeService), 'createGuard');
    await page.write('Empleado', 'employee-3');
    await page.write('Empieza el día', '2027-07-03');
    await page.write('Empieza a las', '09:00');
    await page.write('Termina el día', '2027-07-04');
    await page.write('Termina a las', '10:00');
    await page.press('Guardar');

    expect(create).toHaveBeenCalledWith({
      employeeId: 'employee-3',
      startsAt: '2027-07-03T08:00:00.000Z',
      endsAt: '2027-07-04T09:00:00.000Z',
    });
    expect(page.rows()).toEqual(['Omar Vidal 3 jul 2027, 9:00 4 jul 2027, 10:00 Quitar']);

    await page.press('Quitar');

    expect(page.rows()).toEqual([]);
  });
});
