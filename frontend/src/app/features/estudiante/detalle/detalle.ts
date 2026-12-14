import { DatePipe } from '@angular/common';
import { Component, computed, effect, inject, input, untracked } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MessageModule } from 'primeng/message';

import { crearCarga } from '../../../core/api/carga';
import { CalculadoraPresupuesto } from '../../../shared/components/calculadora-presupuesto/calculadora-presupuesto';
import { Estado } from '../../../shared/components/estado/estado';
import { EtiquetaAlcance, EtiquetaEstado } from '../../../shared/components/etiquetas/etiquetas';
import { Convocatoria, MODALIDADES } from '../../../shared/models/convocatoria.model';
import { ConvocatoriaService } from '../convocatorias/convocatoria.service';

@Component({
  selector: 'app-detalle',
  imports: [DatePipe, RouterLink, MessageModule, CalculadoraPresupuesto, Estado, EtiquetaAlcance, EtiquetaEstado],
  templateUrl: './detalle.html',
})
export class Detalle {
  private readonly service = inject(ConvocatoriaService);

  readonly id = input.required<string>();
  protected readonly modalidades = MODALIDADES;
  protected readonly carga = crearCarga<Convocatoria | null>(() => this.service.detalle(this.id()), null);
  protected readonly pasos = computed(
    () => this.carga.datos()?.rutaConvalidacion?.split('\n').filter((paso) => paso.trim()) ?? [],
  );

  constructor() {
    // La misma pantalla se reutiliza al pasar de una convocatoria a otra (por ejemplo, desde un aviso).
    effect(() => {
      this.id();
      untracked(() => this.carga.cargar());
    });
  }

  protected imagenFallida(evento: Event): void {
    const imagen = evento.target as HTMLImageElement;
    if (!imagen.src.endsWith('img/campus.svg')) {
      imagen.src = 'img/campus.svg';
    }
  }
}
