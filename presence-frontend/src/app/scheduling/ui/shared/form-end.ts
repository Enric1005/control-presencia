import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-form-end',
  template: `
    @if (failure(); as failure) {
      <p class="failure" role="alert">{{ failure }}</p>
    }
    <div class="actions">
      <button type="submit" [disabled]="isSending()">{{ action() }}</button>
      <button type="button" class="secondary" (click)="cancelled.emit()">Cancelar</button>
    </div>
  `,
  styles: `
    .failure {
      margin-bottom: 12px;
    }
  `,
})
export class FormEnd {
  readonly action = input('Guardar');
  readonly failure = input.required<string | null>();
  readonly isSending = input.required<boolean>();
  readonly cancelled = output();
}
