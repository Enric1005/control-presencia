import { TestBed } from '@angular/core/testing';
import { throwError } from 'rxjs';
import { employeeService } from '../../ports/employee-service';
import { PageDriver, setUpScheduling } from '../../testing/scheduling-bed';
import { EmployeesPage } from './employees-page';

describe('EmployeesPage', () => {
  let page: PageDriver;

  beforeEach(async () => {
    setUpScheduling();
    page = await PageDriver.open(EmployeesPage);
  });

  it('shows each employee with center and team', () => {
    expect(page.rows()).toEqual([
      'Diego Santana 104202 Tienda Centro Tardes Activo',
      'Marta Ruiz 104201 Tienda Centro Mañanas Activo',
      'Omar Vidal 104203 Almacén Sur Sin equipo Activo',
    ]);
  });

  it('creates an employee', async () => {
    const create = vi.spyOn(TestBed.inject(employeeService), 'create');
    await page.press('Añadir empleado');
    await page.write('Nombre', 'Pablo Herrera');
    await page.write('Centro', 'center-2');
    await page.write('Correo', 'pablo@example.com');
    await page.write('Contraseña inicial', 'ejemplo1234');
    await page.press('Guardar');

    expect(create).toHaveBeenCalledWith({
      name: 'Pablo Herrera',
      centerId: 'center-2',
      email: 'pablo@example.com',
      password: 'ejemplo1234',
    });
    expect(page.texts('td.main')).toContain('Pablo Herrera');
    expect(page.texts('app-employee-card .hint')[0]).toContain('Código 104204');
  });

  it('keeps the form open when saving fails', async () => {
    vi.spyOn(TestBed.inject(employeeService), 'create').mockReturnValue(
      throwError(() => new Error('El centro no existe')),
    );
    await page.press('Añadir empleado');
    await page.press('Guardar');

    expect(page.texts('form .failure')).toEqual(['El centro no existe']);
  });

  it('changes the team from a later day', async () => {
    await page.press('Diego Santana');
    await page.write('Equipo nuevo', 'team-1');
    await page.write('Desde', '2027-01-04');
    await page.press('Cambiar');

    expect(page.rows()[0]).toBe(
      'Diego Santana 104202 Tienda Centro Tardes Mañanas desde el 4 ene 2027 Activo',
    );
  });

  it('asks before deactivating', async () => {
    await page.press('Diego Santana');
    await page.press('Dar de baja a este empleado');
    expect(page.texts('.badge.off')).toEqual([]);

    await page.press('Sí, dar de baja');

    expect(page.texts('.badge.off')).toEqual(['De baja']);
    expect(page.texts('app-team-change-form')).toEqual([]);
  });
});
