import { Component, input } from '@angular/core';

import { Logo } from '../logo/logo';

/** Dos columnas en escritorio (identidad y formulario); en celular, solo el formulario. */
@Component({
  selector: 'app-panel-marca',
  imports: [Logo],
  template: `
    <div class="grid min-h-screen lg:grid-cols-2">
      <section class="degradado-hero hidden flex-col justify-center gap-6 p-12 text-white lg:flex">
        <app-logo alto="h-20" class="self-start" />
        <div>
          <p class="text-4xl font-bold">UAI Global</p>
          <p class="mt-1 text-slate-300">Universidad Autónoma de Ica</p>
        </div>
        <p class="max-w-md text-lg">Movilidad académica nacional e internacional para pregrado y posgrado.</p>
        <ul class="flex flex-col gap-3 text-slate-200">
          <li><i class="pi pi-bell mr-2 text-teal-300" aria-hidden="true"></i>Convocatorias y alertas de cierre</li>
          <li><i class="pi pi-calculator mr-2 text-teal-300" aria-hidden="true"></i>Calculadora de presupuesto</li>
          <li><i class="pi pi-folder-open mr-2 text-teal-300" aria-hidden="true"></i>Expediente digital</li>
        </ul>
        <p class="text-sm text-slate-400">Sedes Chincha, Ica y Huacho</p>
      </section>

      <main class="flex items-center justify-center p-4">
        <div class="tarjeta w-full p-6 shadow-sm sm:p-8" [class]="ancho()">
          <p class="mb-4 flex items-center gap-2 text-lg font-bold text-primary lg:hidden"><app-logo />UAI Global</p>
          <ng-content />
        </div>
      </main>
    </div>
  `,
})
export class PanelMarca {
  readonly ancho = input('max-w-sm');
}
