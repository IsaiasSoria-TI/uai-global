import { DatePipe, NgTemplateOutlet } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { PaginatorModule } from 'primeng/paginator';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { forkJoin, Observable } from 'rxjs';

import { crearCarga } from '../../../core/api/carga';
import { mensajeError } from '../../../core/api/errores';
import { Estado } from '../../../shared/components/estado/estado';
import { EtiquetaAlcance, EtiquetaEstado } from '../../../shared/components/etiquetas/etiquetas';
import { Carrera, ConvenioAdmin, ConvocatoriaAdmin } from '../../../shared/models/admin.model';
import { Alcance, IMAGEN_POR_DEFECTO } from '../../../shared/models/convocatoria.model';
import { sinAcentos } from '../../../shared/utils/texto';
import { AdminService } from '../admin.service';
import { FormularioConvocatoria } from './formulario-convocatoria';

const POR_PAGINA = 8;

@Component({
  selector: 'app-admin-convocatorias',
  imports: [
    DatePipe,
    NgTemplateOutlet,
    FormsModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    PaginatorModule,
    SelectModule,
    TableModule,
    Estado,
    EtiquetaAlcance,
    EtiquetaEstado,
    FormularioConvocatoria,
  ],
  templateUrl: './convocatorias.html',
})
export class AdminConvocatorias implements OnInit {
  private readonly service = inject(AdminService);
  private readonly toast = inject(MessageService);
  private readonly confirmacion = inject(ConfirmationService);

  protected readonly porPagina = POR_PAGINA;
  protected readonly alcances = [
    { value: 'NACIONAL', label: 'Nacionales' },
    { value: 'INTERNACIONAL', label: 'Internacionales' },
  ];
  protected readonly carga = crearCarga<{
    convocatorias: ConvocatoriaAdmin[];
    convenios: ConvenioAdmin[];
    carreras: Carrera[];
  }>(
    () =>
      forkJoin({
        convocatorias: this.service.convocatorias(),
        convenios: this.service.convenios(),
        carreras: this.service.carreras(),
      }),
    { convocatorias: [], convenios: [], carreras: [] },
  );

  protected readonly texto = signal('');
  protected readonly alcance = signal<Alcance | null>(null);
  private readonly paginaPedida = signal(0);
  protected readonly resultados = computed(() => {
    const buscado = sinAcentos(this.texto().trim());
    return this.carga
      .datos()
      .convocatorias.filter((c) => !this.alcance() || c.alcance === this.alcance())
      .filter(
        (c) =>
          !buscado ||
          sinAcentos(`${c.titulo} ${c.universidad} ${c.pais} ${c.periodo}`).includes(buscado),
      );
  });
  protected readonly primero = computed(() =>
    this.paginaPedida() < this.resultados().length ? this.paginaPedida() : 0,
  );
  protected readonly pagina = computed(() =>
    this.resultados().slice(this.primero(), this.primero() + POR_PAGINA),
  );

  protected readonly formulario = signal<{ convocatoria: ConvocatoriaAdmin | null } | null>(null);
  protected readonly ocupado = signal(false);

  ngOnInit(): void {
    this.carga.cargar();
  }

  protected irA(primero: number): void {
    this.paginaPedida.set(primero);
  }

  protected imagenFallida(evento: Event): void {
    const imagen = evento.target as HTMLImageElement;
    if (!imagen.src.endsWith(IMAGEN_POR_DEFECTO)) {
      imagen.src = IMAGEN_POR_DEFECTO;
    }
  }

  protected guardada(): void {
    this.formulario.set(null);
    this.refrescar();
  }

  protected publicar(c: ConvocatoriaAdmin): void {
    this.confirmar(
      'Publicar convocatoria',
      `Los estudiantes podrán ver «${c.titulo}».`,
      'Publicar',
      false,
      () =>
        this.ejecutar(this.service.accionConvocatoria(c.id, 'publicar'), 'Convocatoria publicada.'),
    );
  }

  protected cerrar(c: ConvocatoriaAdmin): void {
    this.confirmar(
      'Cerrar convocatoria',
      `«${c.titulo}» dejará de recibir postulaciones.`,
      'Cerrar',
      true,
      () => this.ejecutar(this.service.accionConvocatoria(c.id, 'cerrar'), 'Convocatoria cerrada.'),
    );
  }

  protected duplicar(c: ConvocatoriaAdmin): void {
    this.ejecutar(this.service.accionConvocatoria(c.id, 'duplicar'), 'Copia creada como borrador.');
  }

  protected eliminar(c: ConvocatoriaAdmin): void {
    this.confirmar(
      'Eliminar borrador',
      `Se eliminará «${c.titulo}». No se puede deshacer.`,
      'Eliminar',
      true,
      () => this.ejecutar(this.service.eliminarConvocatoria(c.id), 'Borrador eliminado.'),
    );
  }

  private confirmar(
    header: string,
    message: string,
    label: string,
    peligro: boolean,
    accept: () => void,
  ): void {
    this.confirmacion.confirm({
      header,
      message,
      accept,
      acceptButtonProps: { label, severity: peligro ? 'danger' : 'primary' },
      rejectButtonProps: { label: 'Cancelar', severity: 'secondary', outlined: true },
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
        this.ocupado.set(false);
        this.toast.add({ severity: 'error', summary: mensajeError(e) });
      },
    });
  }

  /** Actualiza la lista sin volver a mostrar el esqueleto de carga. */
  private refrescar(): void {
    this.service.convocatorias().subscribe({
      next: (convocatorias) => {
        this.carga.datos.update((d) => ({ ...d, convocatorias }));
        this.ocupado.set(false);
      },
      error: () => {
        this.ocupado.set(false);
        this.carga.cargar();
      },
    });
  }
}
