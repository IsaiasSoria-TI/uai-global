import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { SelectModule } from 'primeng/select';
import { Observable } from 'rxjs';

import { crearCarga } from '../../../core/api/carga';
import { DescargaService } from '../../../core/api/descarga.service';
import { mensajeError } from '../../../core/api/errores';
import { Estado } from '../../../shared/components/estado/estado';
import { EtiquetaPostulacion } from '../../../shared/components/etiquetas/etiquetas';
import { Formatos } from '../../../shared/components/formatos/formatos';
import {
  Documento,
  MAXIMO_PDF,
  Postulacion,
  TIPOS_DOCUMENTO,
} from '../../../shared/models/postulacion.model';
import { PostulacionService } from './postulacion.service';

@Component({
  selector: 'app-expediente',
  imports: [
    DatePipe,
    DecimalPipe,
    FormsModule,
    RouterLink,
    ButtonModule,
    SelectModule,
    Estado,
    EtiquetaPostulacion,
    Formatos,
  ],
  templateUrl: './expediente.html',
})
export class Expediente implements OnInit {
  private readonly service = inject(PostulacionService);
  private readonly toast = inject(MessageService);
  private readonly confirmacion = inject(ConfirmationService);
  private readonly descargas = inject(DescargaService);

  protected readonly tipos = TIPOS_DOCUMENTO;
  protected readonly carga = crearCarga<Postulacion[]>(() => this.service.mias(), []);
  /** Tipo de documento elegido en cada postulación. */
  protected readonly elegidos = signal<Partial<Record<number, string>>>({});
  protected readonly ocupado = signal(false);

  ngOnInit(): void {
    this.carga.cargar();
  }

  protected elegir(id: number, tipo: string): void {
    this.elegidos.update((actual) => ({ ...actual, [id]: tipo }));
  }

  protected subir(p: Postulacion, campo: HTMLInputElement): void {
    const archivo = campo.files?.[0];
    campo.value = '';
    if (!archivo) {
      return;
    }
    if (!archivo.name.toLowerCase().endsWith('.pdf') || archivo.size > MAXIMO_PDF) {
      this.toast.add({ severity: 'warn', summary: 'Solo se admiten archivos PDF de hasta 4 MB.' });
      return;
    }
    this.ejecutar(this.service.subir(p.id, this.elegidos()[p.id]!, archivo), 'Documento adjuntado.');
  }

  protected bajar(p: Postulacion, d: Documento): void {
    this.descargas.descargar(this.service.urlDocumento(p.id, d.id), d.nombreArchivo);
  }

  protected quitar(p: Postulacion, d: Documento): void {
    this.confirmacion.confirm({
      header: 'Quitar documento',
      message: `Se eliminará «${d.nombreArchivo}» de esta postulación.`,
      acceptButtonProps: { label: 'Quitar', severity: 'danger' },
      rejectButtonProps: { label: 'Cancelar', severity: 'secondary', outlined: true },
      accept: () => this.ejecutar(this.service.quitar(p.id, d.id), 'Documento quitado.'),
    });
  }

  protected enviar(p: Postulacion): void {
    this.confirmacion.confirm({
      header: 'Enviar postulación',
      message:
        'La oficina de convenios revisará su expediente. Podrá adjuntar documentos hasta que empiece la revisión.',
      acceptButtonProps: { label: 'Enviar' },
      rejectButtonProps: { label: 'Cancelar', severity: 'secondary', outlined: true },
      accept: () => this.ejecutar(this.service.enviar(p.id), 'Postulación enviada.'),
    });
  }

  private ejecutar(operacion: Observable<unknown>, exito: string): void {
    this.ocupado.set(true);
    operacion.subscribe({
      next: () => {
        this.toast.add({ severity: 'success', summary: exito });
        this.refrescar();
      },
      error: (e: HttpErrorResponse) => {
        this.toast.add({ severity: 'error', summary: mensajeError(e) });
        this.refrescar();
      },
    });
  }

  /** Actualiza sin volver a mostrar el esqueleto de carga. */
  private refrescar(): void {
    this.service.mias().subscribe({
      next: (lista) => {
        this.carga.datos.set(lista);
        this.ocupado.set(false);
      },
      error: () => {
        this.ocupado.set(false);
        this.carga.cargar();
      },
    });
  }
}
