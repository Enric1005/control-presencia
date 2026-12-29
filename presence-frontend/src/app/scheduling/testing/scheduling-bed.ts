import { Type } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { clock } from '../../core/ports/clock';
import { MockCenterService } from '../adapters/mock-center-service';
import { MockEmployeeService } from '../adapters/mock-employee-service';
import { MockScheduleChangeService } from '../adapters/mock-schedule-change-service';
import { MockScheduleService } from '../adapters/mock-schedule-service';
import { centerService } from '../ports/center-service';
import { employeeService } from '../ports/employee-service';
import { scheduleChangeService } from '../ports/schedule-change-service';
import { scheduleService } from '../ports/schedule-service';
import { schedulingUseCases } from '../use-cases/scheduling-use-cases';

export function setUpScheduling(): void {
  TestBed.configureTestingModule({
    providers: [
      ...schedulingUseCases,
      { provide: clock, useValue: () => Date.parse('2026-12-29T12:00:00Z') },
      { provide: centerService, useClass: MockCenterService },
      { provide: employeeService, useClass: MockEmployeeService },
      { provide: scheduleService, useClass: MockScheduleService },
      { provide: scheduleChangeService, useClass: MockScheduleChangeService },
    ],
  });
}

export class PageDriver {
  private constructor(private readonly fixture: ComponentFixture<unknown>) {}

  static async open(page: Type<unknown>): Promise<PageDriver> {
    const fixture = TestBed.createComponent(page);
    await fixture.whenStable();
    return new PageDriver(fixture);
  }

  texts(selector: string): string[] {
    return this.all(selector).map(textOf);
  }

  rows(): string[] {
    return this.all<HTMLTableRowElement>('tbody tr').map((row) =>
      [...row.cells].map(textOf).join(' '),
    );
  }

  async press(label: string): Promise<void> {
    this.find('button', label).click();
    await this.fixture.whenStable();
  }

  async submit(): Promise<void> {
    this.all<HTMLButtonElement>('button[type="submit"]')[0].click();
    await this.fixture.whenStable();
  }

  async write(label: string, value: string): Promise<void> {
    const field = this.find('label', label).querySelector<HTMLInputElement>('input, select')!;
    field.value = value;
    field.dispatchEvent(new Event(field.tagName === 'SELECT' ? 'change' : 'input'));
    await this.fixture.whenStable();
  }

  async choose(label: string): Promise<void> {
    this.find('label', label).querySelector('input')!.click();
    await this.fixture.whenStable();
  }

  private find<E extends HTMLElement>(selector: string, name: string): E {
    const shown = this.all<E>(selector);
    const exact = shown.find((element) => nameOf(element) === name);
    return exact ?? shown.find((element) => nameOf(element).startsWith(name))!;
  }

  private all<E extends HTMLElement>(selector: string): E[] {
    return [...this.fixture.nativeElement.querySelectorAll(selector)];
  }
}

function nameOf(element: HTMLElement): string {
  return element.getAttribute('aria-label') ?? textOf(element);
}

function textOf(element: HTMLElement): string {
  return element.textContent!.replace(/\s+/g, ' ').trim();
}
