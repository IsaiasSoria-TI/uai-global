import { Component, input, signal } from '@angular/core';

/** Logo de la universidad (public/img/marca/); si falta, un recuadro que marca su lugar. */
@Component({
  selector: 'app-logo',
  host: { class: 'inline-flex' },
  template: `
    @if (falta()) {
      <span class="flex items-center justify-center rounded border border-dashed border-current px-2 text-xs opacity-70" [class]="alto()">Logo</span>
    } @else {
      <img [src]="claro() ? 'img/marca/logo-claro.png' : 'img/marca/logo.png'" alt="Universidad Autónoma de Ica" width="362" height="111" class="w-auto object-contain" [class]="alto()" (error)="falta.set(true)" />
    }
  `,
})
export class Logo {
  /** Versión con letras blancas, para fondos oscuros. */
  readonly claro = input(false);
  /** Clase de altura de Tailwind. */
  readonly alto = input('h-11');
  protected readonly falta = signal(false);
}
