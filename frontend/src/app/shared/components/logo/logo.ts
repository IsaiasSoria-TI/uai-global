import { Component, input, signal } from '@angular/core';

/** Logo de la universidad (public/img/marca/logo.png); si falta, un recuadro que marca su lugar. */
@Component({
  selector: 'app-logo',
  host: { class: 'inline-flex' },
  template: `
    @if (falta()) {
      <span class="flex items-center justify-center rounded border border-dashed border-current px-2 text-xs opacity-70" [class]="alto()">Logo</span>
    } @else {
      <img src="img/marca/logo.png" alt="Universidad Autónoma de Ica" class="w-auto rounded-lg bg-white object-contain p-1.5" [class]="alto()" (error)="falta.set(true)" />
    }
  `,
})
export class Logo {
  /** Clase de altura de Tailwind. */
  readonly alto = input('h-11');
  protected readonly falta = signal(false);
}
