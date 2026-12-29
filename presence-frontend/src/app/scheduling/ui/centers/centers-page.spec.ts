import { TestBed } from '@angular/core/testing';
import { throwError } from 'rxjs';
import { centerService } from '../../ports/center-service';
import { PageDriver, setUpScheduling } from '../../testing/scheduling-bed';
import { CentersPage } from './centers-page';

describe('CentersPage', () => {
  let page: PageDriver;

  beforeEach(async () => {
    setUpScheduling();
    page = await PageDriver.open(CentersPage);
  });

  it('shows the centers and the next holidays of the first one', () => {
    expect(page.texts('.card strong')).toEqual(['Tienda Centro', 'Almacén Sur']);
    expect(page.texts('.card .hint')).toEqual([
      'Hora de Canarias. Cierra a las 19:00',
      'Hora de Canarias. No cierra',
    ]);
    expect(page.texts('td.main')).toEqual(['Año Nuevo', 'Reyes']);
  });

  it('adds and removes a holiday', async () => {
    await page.write('Día', '2027-01-02');
    await page.write('Nombre del festivo', 'Fiesta local');
    await page.press('Añadir festivo');
    expect(page.texts('td.main')).toEqual(['Año Nuevo', 'Fiesta local', 'Reyes']);

    await page.press('Quitar Año Nuevo');

    expect(page.texts('td.main')).toEqual(['Fiesta local', 'Reyes']);
  });

  it('creates a center that never closes and shows it', async () => {
    const create = vi.spyOn(TestBed.inject(centerService), 'create');
    await page.press('Añadir centro');
    await page.write('Nombre', 'Oficina Madrid');
    await page.write('Zona horaria', 'Europe/Madrid');
    await page.press('Guardar');

    expect(create).toHaveBeenCalledWith({
      name: 'Oficina Madrid',
      timeZone: 'Europe/Madrid',
      closingTime: null,
    });
    expect(page.texts('.card[aria-pressed="true"] strong')).toEqual(['Oficina Madrid']);
    expect(page.texts('app-new-center-form')).toEqual([]);
  });

  it('explains why a holiday was refused and keeps what was written', async () => {
    const service = TestBed.inject(centerService);
    vi.spyOn(service, 'addHoliday').mockReturnValue(
      throwError(() => new Error('Ese día ya es festivo')),
    );

    await page.write('Día', '2027-01-06');
    await page.press('Añadir festivo');

    expect(page.texts('.failure')).toEqual(['Ese día ya es festivo']);
    expect(page.texts('td.main')).toEqual(['Año Nuevo', 'Reyes']);
  });
});
