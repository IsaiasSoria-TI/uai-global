import { Component, input } from '@angular/core';

@Component({
  selector: 'app-en-construccion',
  template: `
    <section class="rounded-xl border border-dashed border-surface-300 bg-white p-8 text-center">
      <i class="pi pi-wrench mb-3 text-3xl text-surface-400"></i>
      <h1 class="text-xl font-semibold">{{ titulo() }}</h1>
      <p class="text-surface-500">Módulo en construcción.</p>
    </section>
  `,
})
export class EnConstruccion {
  readonly titulo = input.required<string>();
}
