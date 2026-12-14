import { Component, computed, input } from '@angular/core';

import { Alcance, ALCANCES, EstadoVisible, ESTADOS } from '../../models/convocatoria.model';

const ESTILO_ALCANCE: Record<Alcance, string> = {
  NACIONAL: 'bg-[#0f766e] text-white',
  INTERNACIONAL: 'bg-[#1d4ed8] text-white',
};

const ESTILO_ESTADO: Record<EstadoVisible, string> = {
  ABIERTA: 'bg-green-100 text-green-800 border border-green-300',
  PROXIMA: 'bg-amber-100 text-amber-900 border border-amber-300',
  CERRADA: 'bg-red-100 text-red-800 border border-red-300',
};

@Component({
  selector: 'app-etiqueta-alcance',
  template: `<span class="rounded-md px-2 py-1 text-xs font-bold shadow" [class]="estilo()">{{ texto() }}</span>`,
})
export class EtiquetaAlcance {
  readonly valor = input.required<Alcance>();
  protected readonly estilo = computed(() => ESTILO_ALCANCE[this.valor()]);
  protected readonly texto = computed(() => ALCANCES[this.valor()]);
}

@Component({
  selector: 'app-etiqueta-estado',
  template: `<span class="rounded-md px-2 py-1 text-xs font-bold" [class]="estilo()">{{ texto() }}</span>`,
})
export class EtiquetaEstado {
  readonly valor = input.required<EstadoVisible>();
  protected readonly estilo = computed(() => ESTILO_ESTADO[this.valor()]);
  protected readonly texto = computed(() => ESTADOS[this.valor()]);
}
