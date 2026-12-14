import { HttpClient } from '@angular/common/http';
import { DestroyRef, inject, Injectable, signal } from '@angular/core';
import { catchError, EMPTY, Subscription, switchMap, timer } from 'rxjs';

export interface Alerta {
  clave: string;
  tipo: 'NUEVA' | 'CIERRE' | 'ESTADO';
  mensaje: string;
  convocatoriaId: number;
  fecha: string;
}

export const ICONOS_ALERTA: Record<Alerta['tipo'], string> = {
  NUEVA: 'pi-megaphone',
  CIERRE: 'pi-clock',
  ESTADO: 'pi-folder-open',
};

/** Alertas del estudiante, refrescadas cada minuto mientras la pantalla está abierta. */
@Injectable({ providedIn: 'root' })
export class AlertasService {
  private readonly http = inject(HttpClient);
  private consulta?: Subscription;

  readonly alertas = signal<Alerta[]>([]);

  iniciar(destruir: DestroyRef): void {
    this.consulta?.unsubscribe();
    this.alertas.set([]);
    this.consulta = timer(0, 60_000)
      .pipe(switchMap(() => this.http.get<Alerta[]>('/api/estudiante/alertas').pipe(catchError(() => EMPTY))))
      .subscribe((lista) => this.alertas.set(lista));
    destruir.onDestroy(() => this.consulta?.unsubscribe());
  }
}
