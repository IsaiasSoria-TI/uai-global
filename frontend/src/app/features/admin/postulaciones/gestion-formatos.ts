import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';

import { crearCarga } from '../../../core/api/carga';
import { DescargaService } from '../../../core/api/descarga.service';
import { mensajeError } from '../../../core/api/errores';
import { Estado } from '../../../shared/components/estado/estado';
import { Convocatoria } from '../../../shared/models/convocatoria.model';
import { Formato, MAXIMO_PDF } from '../../../shared/models/postulacion.model';
import { RevisionService } from './revision.service';

/** Formatos que el estudiante descarga desde cada convocatoria. */
@Component({
  selector: 'app-gestion-formatos',
  imports: [FormsModule, ButtonModule, InputTextModule, SelectModule, Estado],
  templateUrl: './gestion-formatos.html',
})
export class GestionFormatos implements OnInit {
  private readonly service = inject(RevisionService);
  private readonly toast = inject(MessageService);
  private readonly confirmacion = inject(ConfirmationService);
  private readonly descargas = inject(DescargaService);

  protected readonly convocatorias = crearCarga<Convocatoria[]>(
    () => this.service.convocatorias(),
    [],
  );
  protected readonly seleccionada = signal<number | null>(null);
  protected readonly formatos = crearCarga<Formato[]>(
    () => this.service.formatos(this.seleccionada()!),
    [],
  );
  protected readonly nombre = signal('');
  protected readonly url = signal('');
  protected readonly archivo = signal<File | null>(null);
  protected readonly guardando = signal(false);

  ngOnInit(): void {
    this.convocatorias.cargar();
  }

  protected seleccionar(id: number): void {
    this.seleccionada.set(id);
    this.formatos.cargar();
  }

  protected adjuntar(campo: HTMLInputElement): void {
    const archivo = campo.files?.[0] ?? null;
    if (archivo && (!archivo.name.toLowerCase().endsWith('.pdf') || archivo.size > MAXIMO_PDF)) {
      this.toast.add({ severity: 'warn', summary: 'Solo se admiten archivos PDF de hasta 5 MB.' });
      campo.value = '';
      this.archivo.set(null);
      return;
    }
    this.archivo.set(archivo);
  }

  protected agregar(campo: HTMLInputElement): void {
    this.guardando.set(true);
    this.service
      .agregarFormato(this.seleccionada()!, this.nombre().trim(), this.url().trim(), this.archivo())
      .subscribe({
        next: () => {
          this.guardando.set(false);
          this.nombre.set('');
          this.url.set('');
          this.archivo.set(null);
          campo.value = '';
          this.toast.add({ severity: 'success', summary: 'Formato agregado.' });
          this.formatos.cargar();
        },
        error: (e: HttpErrorResponse) => {
          this.guardando.set(false);
          this.toast.add({ severity: 'error', summary: mensajeError(e) });
        },
      });
  }

  protected bajar(f: Formato): void {
    this.descargas.descargar(
      `/api/convocatorias/${f.convocatoriaId}/formatos/${f.id}/archivo`,
      `${f.nombre}.pdf`,
    );
  }

  protected eliminar(f: Formato): void {
    this.confirmacion.confirm({
      header: 'Eliminar formato',
      message: `Los estudiantes ya no podrán descargar «${f.nombre}».`,
      acceptButtonProps: { label: 'Eliminar', severity: 'danger' },
      rejectButtonProps: { label: 'Cancelar', severity: 'secondary', outlined: true },
      accept: () => {
        this.guardando.set(true);
        this.service.eliminarFormato(f.id).subscribe({
          next: () => {
            this.guardando.set(false);
            this.toast.add({ severity: 'success', summary: 'Formato eliminado.' });
            this.formatos.cargar();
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
