import { TestBed } from '@angular/core/testing';
import { MockInstance } from 'vitest';
import { ScheduleService, scheduleService } from '../../ports/schedule-service';
import { PageDriver, setUpScheduling } from '../../testing/scheduling-bed';
import { SchedulesPage } from './schedules-page';

describe('SchedulesPage', () => {
  let page: PageDriver;
  let create: MockInstance<ScheduleService['create']>;

  beforeEach(async () => {
    setUpScheduling();
    create = vi.spyOn(TestBed.inject(scheduleService), 'create');
    page = await PageDriver.open(SchedulesPage);
    await page.press('Añadir horario');
  });

  it('creates a continuous schedule', async () => {
    await page.write('Nombre', 'Almacén');
    await page.press('Viernes');
    await page.press('Sábado');
    await page.write('Entrada', '07:00');
    await page.write('Salida', '15:00');
    await page.press('Guardar');

    expect(create).toHaveBeenCalledWith('Almacén', {
      type: 'CONTINUOUS',
      workingDays: ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'SATURDAY'],
      slot: { start: '07:00', end: '15:00' },
      worksOnHolidays: false,
    });
    expect(page.texts('app-schedule-card h2')).toEqual(['Oficina', 'Almacén']);
  });

  it('creates a split schedule that also works on holidays', async () => {
    await page.press('Partido');
    await page.write('Nombre', 'Restaurante');
    await page.write('Tramo 1: Entrada', '12:00');
    await page.write('Tramo 1: Salida', '16:00');
    await page.write('Tramo 2: Entrada', '20:00');
    await page.write('Tramo 2: Salida', '00:00');
    await page.choose('Se trabaja también en festivo');
    await page.press('Guardar');

    expect(create).toHaveBeenCalledWith('Restaurante', {
      type: 'SPLIT',
      workingDays: ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'],
      slots: [
        { start: '12:00', end: '16:00' },
        { start: '20:00', end: '00:00' },
      ],
      worksOnHolidays: true,
    });
  });

  it('creates a rotating schedule day by day', async () => {
    await page.press('Turnos');
    await page.write('Nombre', 'Urgencias');
    await page.write('Entrada', '23:00');
    await page.write('Salida', '07:00');
    await page.press('Añadir turno');
    await page.press('Añadir día libre');
    await page.press('Añadir día libre');
    await page.press('Quitar el último');
    await page.press('Guardar');

    expect(create).toHaveBeenCalledWith('Urgencias', {
      type: 'ROTATING',
      cycle: [{ start: '23:00', end: '07:00' }, null],
      worksOnHolidays: false,
    });
  });
});
