import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Icon } from '../../../core/ui/icon';
import { Loaded } from '../../../core/ui/loaded';
import { Employee, StaffMember } from '../../domain/employee';
import { ManageEmployees, Staff } from '../../use-cases/manage-employees';
import { EmployeeCard } from './employee-card';
import { NewEmployeeForm } from './new-employee-form';

type Panel = 'none' | 'new' | 'card';

@Component({
  selector: 'app-employees-page',
  imports: [EmployeeCard, FormsModule, Icon, NewEmployeeForm],
  templateUrl: './employees-page.html',
  styleUrl: './employees-page.css',
})
export class EmployeesPage {
  private readonly manageEmployees = inject(ManageEmployees);
  private readonly loaded = new Loaded<Staff>();
  private readonly openedId = signal('');

  protected readonly staff = this.loaded.value;
  protected readonly failure = this.loaded.failure;
  protected readonly search = signal('');
  protected readonly centerId = signal('');
  protected readonly panel = signal<Panel>('none');
  protected readonly opened = computed(() =>
    this.staff()?.members.find((member) => member.employee.id === this.openedId()),
  );
  protected readonly found = computed(() =>
    (this.staff()?.members ?? []).filter((member) => this.matches(member)),
  );

  constructor() {
    this.reload();
  }

  protected open(member: StaffMember): void {
    this.openedId.set(member.employee.id);
    this.panel.set('card');
  }

  protected showCreated(employee: Employee): void {
    this.openedId.set(employee.id);
    this.panel.set('card');
    this.reload();
  }

  protected reload(): void {
    this.loaded.load(this.manageEmployees.staff());
  }

  private matches({ employee }: StaffMember): boolean {
    const text = plain(this.search());
    const isInCenter = this.centerId() === '' || employee.centerId === this.centerId();
    return isInCenter && (plain(employee.name).includes(text) || employee.code.includes(text));
  }
}

function plain(text: string): string {
  return text
    .trim()
    .toLowerCase()
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '');
}
