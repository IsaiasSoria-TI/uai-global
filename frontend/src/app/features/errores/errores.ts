import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-pagina-error',
  imports: [RouterLink],
  template: `
    <main class="flex min-h-[60vh] flex-col items-center justify-center gap-3 p-6 text-center">
      <p class="text-6xl font-bold text-primary">{{ codigo() }}</p>
      <h1 class="text-2xl font-semibold">{{ titulo() }}</h1>
      <p class="text-slate-500">{{ detalle() }}</p>
      <a routerLink="/" class="font-semibold text-primary underline">Volver al inicio</a>
    </main>
  `,
})
export class PaginaError {
  /** Dato de la ruta. */
  readonly codigo = input('404');
  protected readonly titulo = computed(() => (this.codigo() === '403' ? 'Acceso denegado' : 'Página no encontrada'));
  protected readonly detalle = computed(() =>
    this.codigo() === '403'
      ? 'Su cuenta no tiene permiso para ver esta página.'
      : 'La dirección no existe o cambió de lugar.',
  );
}
