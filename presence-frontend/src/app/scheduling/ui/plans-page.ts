import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-plans-page',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './plans-page.html',
  styleUrl: './plans-page.css',
})
export class PlansPage {
  protected readonly sections = [
    { path: 'schedules', label: 'Horarios' },
    { path: 'assignments', label: 'Asignaciones' },
    { path: 'guards', label: 'Guardias' },
    { path: 'exceptions', label: 'Excepciones' },
  ];
}
