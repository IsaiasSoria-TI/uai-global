import { Component, input, output } from '@angular/core';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { SkeletonModule } from 'primeng/skeleton';

/** Envuelve el contenido de una pantalla con sus estados de carga, error y vacío. */
@Component({
  selector: 'app-estado',
  imports: [ButtonModule, MessageModule, SkeletonModule],
  template: `
    @if (cargando()) {
      <div class="flex flex-col gap-3" role="status" aria-label="Cargando">
        <p-skeleton height="2rem" width="40%" />
        <p-skeleton height="8rem" />
        <p-skeleton height="8rem" />
      </div>
    } @else if (error()) {
      <div class="flex flex-col items-start gap-3" role="alert">
        <p-message severity="error">{{ textoError() }}</p-message>
        <p-button label="Reintentar" icon="pi pi-refresh" (onClick)="reintentar.emit()" />
      </div>
    } @else if (vacio()) {
      <div class="tarjeta p-8 text-center text-slate-600">
        <i class="pi pi-inbox mb-3 text-3xl text-slate-400" aria-hidden="true"></i>
        <p>{{ textoVacio() }}</p>
      </div>
    } @else {
      <ng-content />
    }
  `,
})
export class Estado {
  readonly cargando = input(false);
  readonly error = input(false);
  readonly vacio = input(false);
  readonly textoVacio = input('No hay información para mostrar.');
  readonly textoError = input('No se pudo cargar la información.');
  readonly reintentar = output<void>();
}
