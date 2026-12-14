import { Component, computed, inject, OnInit } from '@angular/core';

import { crearCarga } from '../../../core/api/carga';
import { Estado } from '../../../shared/components/estado/estado';
import { Reporte } from '../../../shared/models/admin.model';
import { ESTADOS_POSTULACION, EstadoPostulacion } from '../../../shared/models/postulacion.model';
import { AdminService } from '../admin.service';

@Component({
  selector: 'app-reportes',
  imports: [Estado],
  template: `
    <h1 class="mb-1 text-2xl font-bold">Reportes</h1>
    <p class="mb-4 text-sm text-slate-600">
      Postulaciones enviadas (los borradores de los estudiantes no cuentan).
    </p>

    <app-estado [cargando]="carga.cargando()" [error]="carga.error()" (reintentar)="carga.cargar()">
      @if (carga.datos(); as r) {
        <section class="tarjeta mb-4 p-5">
          <h2 class="font-semibold">Tasa de postulación</h2>
          <p class="text-3xl font-bold text-primary">{{ r.tasa }} %</p>
          <p class="text-sm text-slate-500">
            {{ r.postulantes }} de {{ r.estudiantes }} estudiantes activos han postulado.
          </p>
        </section>

        <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
          @for (g of grupos(); track g.titulo) {
            <section class="tarjeta p-5">
              <h2 class="mb-3 font-semibold">{{ g.titulo }}</h2>
              <ul class="flex flex-col gap-2 text-sm">
                @for (fila of g.filas; track fila.nombre) {
                  <li>
                    <div class="flex justify-between gap-2">
                      <span>{{ fila.nombre }}</span>
                      <strong>{{ fila.total }}</strong>
                    </div>
                    <div class="h-2 rounded-full bg-slate-100" aria-hidden="true">
                      <div
                        class="h-2 rounded-full bg-primary"
                        [style.width.%]="(fila.total * 100) / g.maximo"
                      ></div>
                    </div>
                  </li>
                } @empty {
                  <li class="text-slate-500">Sin postulaciones todavía.</li>
                }
              </ul>
            </section>
          }
        </div>
      }
    </app-estado>
  `,
})
export class Reportes implements OnInit {
  private readonly service = inject(AdminService);

  protected readonly carga = crearCarga<Reporte | null>(() => this.service.reporte(), null);
  protected readonly grupos = computed(() => {
    const r = this.carga.datos();
    if (!r) {
      return [];
    }
    const estados = r.porEstado.map((c) => ({
      ...c,
      nombre: ESTADOS_POSTULACION[c.nombre as EstadoPostulacion] ?? c.nombre,
    }));
    return [
      { titulo: 'Por estado', filas: estados },
      { titulo: 'Por sede', filas: r.porSede },
      { titulo: 'Por carrera', filas: r.porCarrera },
      { titulo: 'Por país de destino', filas: r.porPais },
    ].map((g) => ({ ...g, maximo: Math.max(1, ...g.filas.map((f) => f.total)) }));
  });

  ngOnInit(): void {
    this.carga.cargar();
  }
}
