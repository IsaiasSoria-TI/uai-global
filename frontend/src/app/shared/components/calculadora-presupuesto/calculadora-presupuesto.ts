import { DecimalPipe } from '@angular/common';
import { Component, computed, input, linkedSignal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { InputNumberModule } from 'primeng/inputnumber';

import { Costos } from '../../models/convocatoria.model';

type Campo = 'pasaje' | 'visa' | 'seguro' | 'alojamiento' | 'alimentacion' | 'transporte' | 'meses' | 'otros';
type Valores = Record<Campo, number>;

/** Misma fórmula que el backend, más «otros»: recalcula al instante lo que edita el estudiante. */
export function totalPresupuesto(v: Valores): number {
  const mensual = v.alojamiento + v.alimentacion + v.transporte;
  return Math.round((v.pasaje + v.visa + v.seguro + mensual * v.meses + v.otros) * 100) / 100;
}

@Component({
  selector: 'app-calculadora-presupuesto',
  imports: [DecimalPipe, FormsModule, ButtonModule, InputNumberModule],
  template: `
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
      @for (c of campos; track c.campo) {
        <div class="flex min-w-0 flex-col gap-1">
          <label [for]="'calc-' + c.campo" class="text-sm font-medium">{{ c.etiqueta }}</label>
          <p-inputnumber [inputId]="'calc-' + c.campo" [ngModel]="valores()[c.campo]" (onInput)="cambiar(c.campo, $event.value)"
            [min]="c.campo === 'meses' ? 1 : 0" [max]="c.campo === 'meses' ? 24 : 1000000"
            [maxFractionDigits]="c.campo === 'meses' ? 0 : 2" locale="en-US" [fluid]="true" />
        </div>
      }
    </div>

    <div class="mt-4 flex flex-wrap items-center justify-between gap-3 rounded-xl border border-green-300 bg-green-50 p-4" aria-live="polite">
      <span class="font-semibold">Presupuesto total estimado</span>
      <span class="text-2xl font-bold text-green-800">S/ {{ total() | number: '1.2-2' }}</span>
    </div>
    <div class="mt-2 flex flex-wrap items-center justify-between gap-2">
      <p class="text-xs text-slate-500">Montos referenciales en soles. Total = pasaje + visa + seguro + (costos mensuales × meses) + otros.</p>
      <p-button label="Restablecer" icon="pi pi-refresh" severity="secondary" size="small" (onClick)="restablecer()" />
    </div>
  `,
})
export class CalculadoraPresupuesto {
  readonly costos = input.required<Costos>();

  protected readonly campos: { campo: Campo; etiqueta: string }[] = [
    { campo: 'pasaje', etiqueta: 'Pasaje ida y vuelta (S/)' },
    { campo: 'visa', etiqueta: 'Visa (S/)' },
    { campo: 'seguro', etiqueta: 'Seguro (S/)' },
    { campo: 'meses', etiqueta: 'Meses' },
    { campo: 'alojamiento', etiqueta: 'Alojamiento al mes (S/)' },
    { campo: 'alimentacion', etiqueta: 'Alimentación al mes (S/)' },
    { campo: 'transporte', etiqueta: 'Transporte al mes (S/)' },
    { campo: 'otros', etiqueta: 'Otros gastos (S/)' },
  ];

  // Se vuelve a precargar cuando cambia el destino.
  protected readonly valores = linkedSignal<Valores>(() => inicial(this.costos()));
  protected readonly total = computed(() => totalPresupuesto(this.valores()));

  protected cambiar(campo: Campo, valor: number | string | null): void {
    const numero = Math.max(0, Number(valor) || 0);
    this.valores.update((v) => ({ ...v, [campo]: numero }));
  }

  protected restablecer(): void {
    this.valores.set(inicial(this.costos()));
  }
}

function inicial({ total: _, ...costos }: Costos): Valores {
  return { ...costos, otros: 0 };
}
