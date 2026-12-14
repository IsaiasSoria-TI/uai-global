import { DatePipe } from '@angular/common';
import { Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { Router, RouterLink } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { forkJoin } from 'rxjs';

import { crearCarga } from '../../../core/api/carga';
import { mensajeError } from '../../../core/api/errores';
import { CalculadoraPresupuesto } from '../../../shared/components/calculadora-presupuesto/calculadora-presupuesto';
import { Estado } from '../../../shared/components/estado/estado';
import { EtiquetaAlcance, EtiquetaEstado } from '../../../shared/components/etiquetas/etiquetas';
import { Formatos } from '../../../shared/components/formatos/formatos';
import { Convocatoria, MODALIDADES } from '../../../shared/models/convocatoria.model';
import { Elegibilidad, Formato } from '../../../shared/models/postulacion.model';
import { ConvocatoriaService } from '../convocatorias/convocatoria.service';
import { PostulacionService } from '../expediente/postulacion.service';

@Component({
  selector: 'app-detalle',
  imports: [
    DatePipe,
    RouterLink,
    ButtonModule,
    MessageModule,
    CalculadoraPresupuesto,
    Estado,
    EtiquetaAlcance,
    EtiquetaEstado,
    Formatos,
  ],
  templateUrl: './detalle.html',
})
export class Detalle {
  private readonly service = inject(ConvocatoriaService);
  private readonly postulaciones = inject(PostulacionService);
  private readonly router = inject(Router);
  private readonly toast = inject(MessageService);
  private readonly title = inject(Title);

  readonly id = input.required<string>();
  protected readonly modalidades = MODALIDADES;
  protected readonly carga = crearCarga<Convocatoria | null>(
    () => this.service.detalle(this.id()),
    null,
  );
  protected readonly pasos = computed(
    () =>
      this.carga
        .datos()
        ?.rutaConvalidacion?.split('\n')
        .filter((paso) => paso.trim()) ?? [],
  );

  protected readonly postulacion = crearCarga<{
    elegibilidad: Elegibilidad | null;
    formatos: Formato[];
  }>(
    () =>
      forkJoin({
        elegibilidad: this.postulaciones.elegibilidad(this.id()),
        formatos: this.postulaciones.formatos(this.id()),
      }),
    { elegibilidad: null, formatos: [] },
  );
  protected readonly postulando = signal(false);

  constructor() {
    effect(() => {
      const convocatoria = this.carga.datos();
      if (convocatoria) {
        this.title.setTitle(`${convocatoria.titulo} · UAI Global`);
      }
    });
    // La misma pantalla se reutiliza al pasar de una convocatoria a otra (por ejemplo, desde un aviso).
    effect(() => {
      this.id();
      untracked(() => {
        this.carga.cargar();
        this.postulacion.cargar();
      });
    });
  }

  protected postular(convocatoriaId: number): void {
    this.postulando.set(true);
    this.postulaciones.postular(convocatoriaId).subscribe({
      next: () => {
        this.postulando.set(false);
        this.toast.add({
          severity: 'success',
          summary: 'Postulación creada. Adjunte sus documentos y envíela.',
        });
        this.router.navigate(['/estudiante/expediente']);
      },
      error: (e) => {
        this.postulando.set(false);
        this.toast.add({ severity: 'error', summary: mensajeError(e) });
        this.postulacion.cargar();
      },
    });
  }

  protected imagenFallida(evento: Event): void {
    const imagen = evento.target as HTMLImageElement;
    if (!imagen.src.endsWith('img/campus.svg')) {
      imagen.src = 'img/campus.svg';
    }
  }
}
