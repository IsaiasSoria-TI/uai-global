import { HttpClient } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { SelectModule } from 'primeng/select';

import { crearCarga } from '../../../core/api/carga';
import { CalculadoraPresupuesto } from '../../../shared/components/calculadora-presupuesto/calculadora-presupuesto';
import { Estado } from '../../../shared/components/estado/estado';
import { Costos } from '../../../shared/models/convocatoria.model';

interface Destino {
  universidadId: number;
  universidad: string;
  ciudad: string;
  pais: string;
  costos: Costos;
}

@Component({
  selector: 'app-calculadora',
  imports: [FormsModule, SelectModule, CalculadoraPresupuesto, Estado],
  template: `
    <h1 class="mb-1 text-2xl font-bold">Calculadora de presupuesto</h1>
    <p class="mb-5 text-slate-600">Elija un país y un destino, y ajuste los montos a su caso.</p>

    <app-estado [cargando]="destinos.cargando()" [error]="destinos.error()" [vacio]="!destinos.datos().length"
      textoVacio="Todavía no hay destinos registrados." (reintentar)="destinos.cargar()">
      <section class="tarjeta mb-4 grid grid-cols-1 gap-4 p-4 sm:grid-cols-2 sm:p-5">
        <div class="flex min-w-0 flex-col gap-1">
          <label for="pais" class="text-sm font-medium">País</label>
          <p-select inputId="pais" [options]="paises()" [ngModel]="pais()" (ngModelChange)="elegirPais($event)"
            placeholder="Todos los países" [showClear]="true" [fluid]="true" />
        </div>
        <div class="flex min-w-0 flex-col gap-1">
          <label for="destino" class="text-sm font-medium">Destino</label>
          <p-select inputId="destino" [options]="opciones()" optionLabel="etiqueta" optionValue="id" [ngModel]="destinoId()"
            (ngModelChange)="destinoId.set($event)" placeholder="Seleccione un destino" [fluid]="true" />
        </div>
      </section>

      @if (elegido(); as d) {
        <section class="tarjeta p-4 sm:p-5">
          <h2 class="mb-4 text-lg font-semibold">{{ d.universidad }} · {{ d.ciudad }}, {{ d.pais }}</h2>
          <app-calculadora-presupuesto [costos]="d.costos" />
        </section>
      } @else {
        <p class="tarjeta p-8 text-center text-slate-500">Seleccione un destino para ver su presupuesto.</p>
      }
    </app-estado>
  `,
})
export class Calculadora implements OnInit {
  private readonly http = inject(HttpClient);

  protected readonly destinos = crearCarga<Destino[]>(() => this.http.get<Destino[]>('/api/costos/destinos'), []);
  protected readonly pais = signal<string | null>(null);
  protected readonly destinoId = signal<number | null>(null);
  protected readonly paises = computed(() => [...new Set(this.destinos.datos().map((d) => d.pais))]);
  protected readonly opciones = computed(() =>
    this.destinos
      .datos()
      .filter((d) => !this.pais() || d.pais === this.pais())
      .map((d) => ({ id: d.universidadId, etiqueta: `${d.universidad} (${d.ciudad})` })),
  );
  protected readonly elegido = computed(() => this.destinos.datos().find((d) => d.universidadId === this.destinoId()));

  ngOnInit(): void {
    this.destinos.cargar();
  }

  protected elegirPais(pais: string | null): void {
    this.pais.set(pais);
    const opciones = this.opciones();
    // Con un solo destino en el país, se elige directamente.
    this.destinoId.set(opciones.length === 1 ? opciones[0].id : null);
  }
}
