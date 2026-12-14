import { Component, computed, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';

import { crearCarga } from '../../../core/api/carga';
import { Estado } from '../../../shared/components/estado/estado';
import { Indicadores } from '../../../shared/models/admin.model';
import { AdminService } from '../admin.service';

@Component({
  selector: 'app-panel',
  imports: [RouterLink, Estado],
  template: `
    <h1 class="mb-4 text-2xl font-bold">Panel de administración</h1>
    <app-estado [cargando]="carga.cargando()" [error]="carga.error()" (reintentar)="carga.cargar()">
      <dl class="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        @for (i of indicadores(); track i.texto) {
          <div class="tarjeta flex items-center gap-4 p-5">
            <i class="pi {{ i.icono }} text-3xl text-primary" aria-hidden="true"></i>
            <div class="flex flex-col-reverse">
              <dt class="text-sm text-slate-500">{{ i.texto }}</dt>
              <dd class="text-3xl font-bold">{{ i.valor }}</dd>
            </div>
          </div>
        }
      </dl>
    </app-estado>
    <div class="mt-5 flex flex-wrap gap-4 text-sm font-semibold text-primary">
      <a routerLink="/admin/convocatorias" class="hover:underline">Gestionar convocatorias</a>
      <a routerLink="/admin/postulaciones" class="hover:underline">Revisar postulaciones</a>
      <a routerLink="/admin/reportes" class="hover:underline">Ver reportes</a>
    </div>
  `,
})
export class Panel implements OnInit {
  private readonly service = inject(AdminService);

  protected readonly carga = crearCarga<Indicadores | null>(() => this.service.indicadores(), null);
  protected readonly indicadores = computed(() => {
    const d = this.carga.datos();
    return [
      { texto: 'Convocatorias', valor: d?.convocatorias, icono: 'pi-megaphone' },
      { texto: 'Abiertas', valor: d?.abiertas, icono: 'pi-check-circle' },
      { texto: 'Internacionales', valor: d?.internacionales, icono: 'pi-send' },
      { texto: 'Carreras', valor: d?.carreras, icono: 'pi-graduation-cap' },
    ];
  });

  ngOnInit(): void {
    this.carga.cargar();
  }
}
