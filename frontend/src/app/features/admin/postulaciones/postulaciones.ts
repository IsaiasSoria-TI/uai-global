import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { PaginatorModule } from 'primeng/paginator';
import { SelectModule } from 'primeng/select';
import { TextareaModule } from 'primeng/textarea';

import { crearCarga } from '../../../core/api/carga';
import { DescargaService } from '../../../core/api/descarga.service';
import { mensajeError } from '../../../core/api/errores';
import { Estado } from '../../../shared/components/estado/estado';
import { EtiquetaPostulacion } from '../../../shared/components/etiquetas/etiquetas';
import {
  Documento,
  EstadoPostulacion,
  ESTADOS_POSTULACION,
  PostulacionAdmin,
} from '../../../shared/models/postulacion.model';
import { sinAcentos } from '../../../shared/utils/texto';
import { GestionFormatos } from './gestion-formatos';
import { RevisionService } from './revision.service';

const POR_PAGINA = 8;

const opciones = (estados: EstadoPostulacion[]) =>
  estados.map((value) => ({ value, label: ESTADOS_POSTULACION[value] }));

@Component({
  selector: 'app-postulaciones',
  imports: [
    DatePipe,
    DecimalPipe,
    FormsModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    PaginatorModule,
    SelectModule,
    TextareaModule,
    Estado,
    EtiquetaPostulacion,
    GestionFormatos,
  ],
  templateUrl: './postulaciones.html',
})
export class Postulaciones implements OnInit {
  private readonly service = inject(RevisionService);
  private readonly toast = inject(MessageService);
  private readonly confirmacion = inject(ConfirmationService);
  private readonly descargas = inject(DescargaService);

  protected readonly porPagina = POR_PAGINA;
  protected readonly estados = opciones(['ENVIADA', 'EN_REVISION', 'ACEPTADA', 'RECHAZADA']);
  protected readonly decisiones = opciones(['EN_REVISION', 'ACEPTADA', 'RECHAZADA']);
  protected readonly carga = crearCarga<PostulacionAdmin[]>(() => this.service.listar(), []);

  protected readonly estado = signal<EstadoPostulacion | null>(null);
  protected readonly convocatoria = signal<number | null>(null);
  protected readonly texto = signal('');
  private readonly paginaPedida = signal(0);

  protected readonly convocatorias = computed(() => [
    ...new Map(
      this.carga
        .datos()
        .map((p) => [p.convocatoriaId, { value: p.convocatoriaId, label: p.convocatoria }]),
    ).values(),
  ]);
  protected readonly resultados = computed(() => {
    const buscado = sinAcentos(this.texto().trim());
    return this.carga
      .datos()
      .filter((p) => !this.estado() || p.estado === this.estado())
      .filter((p) => !this.convocatoria() || p.convocatoriaId === this.convocatoria())
      .filter(
        (p) =>
          !buscado || sinAcentos(`${p.estudiante} ${p.email} ${p.universidad}`).includes(buscado),
      );
  });
  protected readonly primero = computed(() =>
    this.paginaPedida() < this.resultados().length ? this.paginaPedida() : 0,
  );
  protected readonly pagina = computed(() =>
    this.resultados().slice(this.primero(), this.primero() + POR_PAGINA),
  );

  protected readonly abierta = signal<PostulacionAdmin | null>(null);
  protected readonly decision = signal<EstadoPostulacion | null>(null);
  protected readonly observacion = signal('');
  protected readonly guardando = signal(false);

  ngOnInit(): void {
    this.carga.cargar();
  }

  protected irA(primero: number): void {
    this.paginaPedida.set(primero);
  }

  protected revisar(p: PostulacionAdmin): void {
    this.abierta.set(p);
    this.decision.set(p.estado === 'ENVIADA' ? 'EN_REVISION' : p.estado);
    this.observacion.set(p.observacion ?? '');
  }

  protected bajar(p: PostulacionAdmin, d: Documento): void {
    this.descargas.descargar(this.service.urlDocumento(p.id, d.id), d.nombreArchivo);
  }

  protected guardar(p: PostulacionAdmin): void {
    const nuevo = this.decision()!;
    if (nuevo !== 'RECHAZADA') {
      this.aplicar(p, nuevo);
      return;
    }
    this.confirmacion.confirm({
      header: 'Rechazar postulación',
      message: `${p.estudiante} verá el estado «Rechazada» y su observación.`,
      acceptButtonProps: { label: 'Rechazar', severity: 'danger' },
      rejectButtonProps: { label: 'Cancelar', severity: 'secondary', outlined: true },
      accept: () => this.aplicar(p, nuevo),
    });
  }

  private aplicar(p: PostulacionAdmin, nuevo: EstadoPostulacion): void {
    this.guardando.set(true);
    this.service.cambiarEstado(p.id, nuevo, this.observacion().trim()).subscribe({
      next: (actualizada) => {
        this.guardando.set(false);
        this.abierta.set(null);
        this.carga.datos.update((lista) =>
          lista.map((x) => (x.id === actualizada.id ? actualizada : x)),
        );
        this.toast.add({ severity: 'success', summary: 'Estado actualizado.' });
        // Se vuelve a consultar: el total de aceptadas cambia en todas las tarjetas de la convocatoria.
        this.service.listar().subscribe({
          next: (lista) => this.carga.datos.set(lista),
          error: () => this.carga.cargar(),
        });
      },
      error: (e: HttpErrorResponse) => {
        this.guardando.set(false);
        this.toast.add({ severity: 'error', summary: mensajeError(e) });
      },
    });
  }
}
