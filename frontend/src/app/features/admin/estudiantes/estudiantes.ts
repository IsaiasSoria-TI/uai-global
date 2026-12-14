import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { PaginatorModule } from 'primeng/paginator';

import { Nivel } from '../../../core/auth/auth.models';
import { crearCarga } from '../../../core/api/carga';
import { mensajeError } from '../../../core/api/errores';
import { Estado } from '../../../shared/components/estado/estado';

interface Estudiante {
  id: number;
  nombres: string;
  apellidos: string;
  email: string;
  sede: string | null;
  carrera: string | null;
  nivel: Nivel | null;
  ciclo: number | null;
  activo: boolean;
}

@Component({
  selector: 'app-estudiantes',
  imports: [ButtonModule, DialogModule, InputTextModule, PaginatorModule, Estado],
  template: `
    <h1 class="mb-1 text-2xl font-bold">Estudiantes</h1>
    <p class="mb-4 text-slate-500">Asigne una contraseña temporal a quien haya olvidado la suya.</p>

    <label for="buscar" class="sr-only">Buscar estudiante</label>
    <input pInputText id="buscar" type="search" class="mb-4 w-full sm:w-80" placeholder="Buscar por nombre o correo"
      [value]="busqueda()" (input)="buscar($any($event.target).value)" />

    <app-estado [cargando]="lista.cargando()" [error]="lista.error()" [vacio]="!filtrados().length"
      textoVacio="No hay estudiantes que coincidan." (reintentar)="lista.cargar()">
      <ul class="grid gap-3 md:grid-cols-2">
        @for (e of pagina(); track e.id) {
          <li class="tarjeta flex flex-col gap-2 p-4">
            <p class="font-semibold">{{ e.apellidos }}, {{ e.nombres }}</p>
            <p class="text-sm break-all text-slate-500">{{ e.email }}</p>
            <p class="text-sm">{{ e.carrera ?? 'Sin carrera' }} · {{ e.sede ?? 'Sin sede' }}@if (e.ciclo) { · Ciclo {{ e.ciclo }} }</p>
            <p-button label="Asignar clave temporal" icon="pi pi-key" severity="secondary" size="small"
              [loading]="asignando() === e.id" (onClick)="confirmar(e)" />
          </li>
        }
      </ul>
      <p-paginator [rows]="10" [first]="primero()" [totalRecords]="filtrados().length" (onPageChange)="primero.set($event.first ?? 0)" />
    </app-estado>

    <p-dialog header="Contraseña temporal" [modal]="true" [visible]="clave() !== null" (visibleChange)="clave.set(null)"
      [style]="{ width: '26rem' }" [breakpoints]="{ '640px': '95vw' }">
      <p class="mb-2">Entréguela al estudiante. No se volverá a mostrar.</p>
      <p class="rounded-lg bg-slate-100 p-3 text-center font-mono text-xl select-all">{{ clave() }}</p>
    </p-dialog>
  `,
})
export class Estudiantes implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly confirmacion = inject(ConfirmationService);
  private readonly toast = inject(MessageService);

  protected readonly lista = crearCarga<Estudiante[]>(() => this.http.get<Estudiante[]>('/api/admin/estudiantes'), []);
  protected readonly busqueda = signal('');
  protected readonly primero = signal(0);
  protected readonly clave = signal<string | null>(null);
  protected readonly asignando = signal<number | null>(null);
  protected readonly filtrados = computed(() => {
    const texto = this.busqueda().trim().toLowerCase();
    return this.lista.datos().filter((e) => `${e.nombres} ${e.apellidos} ${e.email}`.toLowerCase().includes(texto));
  });
  protected readonly pagina = computed(() => this.filtrados().slice(this.primero(), this.primero() + 10));

  ngOnInit(): void {
    this.lista.cargar();
  }

  protected buscar(texto: string): void {
    this.busqueda.set(texto);
    this.primero.set(0);
  }

  protected confirmar(e: Estudiante): void {
    this.confirmacion.confirm({
      header: 'Asignar clave temporal',
      message: `La contraseña actual de ${e.nombres} ${e.apellidos} dejará de funcionar. ¿Continuar?`,
      accept: () => this.asignar(e.id),
    });
  }

  private asignar(id: number): void {
    this.asignando.set(id);
    this.http.post<{ clave: string }>(`/api/admin/estudiantes/${id}/clave-temporal`, {}).subscribe({
      next: ({ clave }) => {
        this.asignando.set(null);
        this.clave.set(clave);
      },
      error: (e: HttpErrorResponse) => {
        this.asignando.set(null);
        this.toast.add({ severity: 'error', summary: mensajeError(e) });
      },
    });
  }
}
