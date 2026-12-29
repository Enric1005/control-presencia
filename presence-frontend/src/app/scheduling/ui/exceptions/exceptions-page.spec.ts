import { PageDriver, setUpScheduling } from '../../testing/scheduling-bed';
import { ExceptionsPage } from './exceptions-page';

describe('ExceptionsPage', () => {
  let page: PageDriver;

  beforeEach(async () => {
    setUpScheduling();
    page = await PageDriver.open(ExceptionsPage);
    await page.press('Añadir excepción');
    await page.write('Empleado', 'employee-1');
  });

  it('gives free days that can still be removed', async () => {
    await page.write('Primer día', '2027-01-04');
    await page.write('Último día', '2027-01-08');
    await page.write('Motivo', 'Vacaciones');
    await page.press('Guardar');

    expect(page.rows()).toEqual(['Marta Ruiz 4 ene 2027 a 8 ene 2027 Libre. Vacaciones Quitar']);
  });

  it('changes the hours of a day and cannot remove it once started', async () => {
    await page.write('Primer día', '2026-12-29');
    await page.write('Último día', '2026-12-29');
    await page.choose('Trabaja con otras horas');
    await page.write('Entrada', '10:00');
    await page.write('Salida', '14:00');
    await page.write('Motivo', 'Curso');
    await page.press('Guardar');

    expect(page.rows()).toEqual(['Marta Ruiz 29 dic 2026 10:00 a 14:00. Curso Ya empezó']);
  });
});
