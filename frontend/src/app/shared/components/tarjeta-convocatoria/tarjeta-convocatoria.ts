import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Convocatoria, IMAGEN_POR_DEFECTO } from '../../models/convocatoria.model';
import { EtiquetaAlcance, EtiquetaEstado } from '../etiquetas/etiquetas';

@Component({
  selector: 'app-tarjeta-convocatoria',
  imports: [DatePipe, DecimalPipe, RouterLink, EtiquetaAlcance, EtiquetaEstado],
  host: { class: 'block h-full' },
  templateUrl: './tarjeta-convocatoria.html',
})
export class TarjetaConvocatoria {
  readonly convocatoria = input.required<Convocatoria>();
  readonly seleccionada = input(false);
  /** Las primeras tarjetas cargan su imagen sin esperar; el resto, al acercarse. */
  readonly inmediata = input(false);
  readonly comparar = output<boolean>();
  /** Falso cuando ya hay el máximo elegido. */
  readonly puedeAgregar = input(true);
  readonly limite = output<void>();

  protected alComparar(evento: Event): void {
    const casilla = evento.target as HTMLInputElement;
    if (casilla.checked && !this.puedeAgregar()) {
      casilla.checked = false;
      this.limite.emit();
      return;
    }
    this.comparar.emit(casilla.checked);
  }

  protected imagenFallida(evento: Event): void {
    const imagen = evento.target as HTMLImageElement;
    if (!imagen.src.endsWith(IMAGEN_POR_DEFECTO)) {
      imagen.src = IMAGEN_POR_DEFECTO;
    }
  }
}
