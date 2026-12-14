import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-pagina-error',
  imports: [RouterLink],
  template: `
    <section
      [attr.role]="codigo() === '404' ? 'main' : null"
      class="flex min-h-[60vh] flex-col items-center justify-center gap-3 p-6 text-center"
    >
      <p class="text-6xl font-bold text-primary">{{ codigo() }}</p>
      <h1 class="text-2xl font-semibold">{{ titulo() }}</h1>
      <p class="text-slate-600">{{ detalle() }}</p>
      <a routerLink="/" class="py-2 font-semibold text-primary underline">Volver al inicio</a>
    </section>
  `,
})
export class PaginaError {
  /** Dato de la ruta: 403 o 404. */
  readonly codigo = input.required<string>();
  protected readonly titulo = computed(() =>
    this.codigo() === '403' ? 'Acceso denegado' : 'Página no encontrada',
  );
  protected readonly detalle = computed(() =>
    this.codigo() === '403'
      ? 'Su cuenta no tiene permiso para ver esta página.'
      : 'La dirección no existe o cambió de lugar.',
  );
}
