import { Component, input, model } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Employee } from '../../domain/employee';

@Component({
  selector: 'app-employee-field',
  imports: [FormsModule],
  template: `
    <label class="field">
      Empleado
      <select [ngModelOptions]="{ standalone: true }" [(ngModel)]="employeeId">
        <option value="">Elige un empleado</option>
        @for (employee of employees(); track employee.id) {
          <option [value]="employee.id">{{ employee.name }} ({{ employee.code }})</option>
        }
      </select>
    </label>
  `,
})
export class EmployeeField {
  readonly employeeId = model.required<string>();
  readonly employees = input.required<readonly Employee[]>();
}
