import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';

import { crearCarga } from '../../../core/api/carga';
import { mensajeError } from '../../../core/api/errores';
import { Estado } from '../../../shared/components/estado/estado';
import { Carrera } from '../../../shared/models/admin.model';
import { AdminService } from '../admin.service';

@Component({
  selector: 'app-carreras',
  imports: [FormsModule, ButtonModule, InputTextModule, Estado],
  template: `
    <h1 class="mb-4 text-2xl font-bold">Carreras</h1>

    <form class="tarjeta mb-4 flex flex-wrap items-end gap-3 p-4" (ngSubmit)="agregar()">
      <div class="flex grow flex-col gap-1">
        <label for="carrera" class="text-sm font-semibold">Nueva carrera</label>
        <input
          pInputText
          id="carrera"
          name="carrera"
          maxlength="120"
          [ngModel]="nombre()"
          (ngModelChange)="nombre.set($event)"
        />
      </div>
      <p-button
        type="submit"
        label="Agregar"
        icon="pi pi-plus"
        [loading]="guardando()"
        [disabled]="!nombre().trim()"
      />
    </form>

    <app-estado
      [cargando]="carga.cargando()"
      [error]="carga.error()"
      [vacio]="!carga.datos().length"
      textoVacio="Todavía no hay carreras."
      (reintentar)="carga.cargar()"
    >
      <ul class="tarjeta divide-y divide-slate-100 px-4">
        @for (c of carga.datos(); track c.id) {
          <li class="flex items-center justify-between gap-3 py-2">
            <span>{{ c.nombre }}</span>
            @if (c.enUso) {
              <span class="text-sm text-slate-500">En uso</span>
            } @else {
              <p-button
                icon="pi pi-trash"
                severity="danger"
                [text]="true"
                [ariaLabel]="'Eliminar ' + c.nombre"
                [disabled]="guardando()"
                (onClick)="eliminar(c)"
              />
            }
          </li>
        }
      </ul>
    </app-estado>
  `,
})
export class Carreras implements OnInit {
  private readonly service = inject(AdminService);
  private readonly toast = inject(MessageService);
  private readonly confirmacion = inject(ConfirmationService);

  protected readonly carga = crearCarga<Carrera[]>(() => this.service.carreras(), []);
  protected readonly nombre = signal('');
  protected readonly guardando = signal(false);

  ngOnInit(): void {
    this.carga.cargar();
  }

  protected agregar(): void {
    this.guardando.set(true);
    this.service.agregarCarrera(this.nombre().trim()).subscribe({
      next: () => {
        this.guardando.set(false);
        this.nombre.set('');
        this.toast.add({ severity: 'success', summary: 'Carrera agregada.' });
        this.carga.cargar();
      },
      error: (e: HttpErrorResponse) => {
        this.guardando.set(false);
        this.toast.add({ severity: 'error', summary: mensajeError(e) });
      },
    });
  }

  protected eliminar(c: Carrera): void {
    this.confirmacion.confirm({
      header: 'Eliminar carrera',
      message: `Se eliminará «${c.nombre}».`,
      acceptButtonProps: { label: 'Eliminar', severity: 'danger' },
      rejectButtonProps: { label: 'Cancelar', severity: 'secondary', outlined: true },
      accept: () => {
        this.guardando.set(true);
        this.service.eliminarCarrera(c.id).subscribe({
          next: () => {
            this.guardando.set(false);
            this.toast.add({ severity: 'success', summary: 'Carrera eliminada.' });
            this.carga.cargar();
          },
          error: (e: HttpErrorResponse) => {
            this.guardando.set(false);
            this.toast.add({ severity: 'error', summary: mensajeError(e) });
          },
        });
      },
    });
  }
}
