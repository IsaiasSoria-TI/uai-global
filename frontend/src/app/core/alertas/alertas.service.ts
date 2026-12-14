import { HttpClient } from '@angular/common/http';
import { computed, DestroyRef, inject, Injectable, signal } from '@angular/core';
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

const VISTAS = 'uai.alertas.vistas';

/** Alertas del estudiante, refrescadas cada minuto mientras la pantalla está abierta. */
@Injectable({ providedIn: 'root' })
export class AlertasService {
  private readonly http = inject(HttpClient);
  private readonly vistas = signal<string[]>(JSON.parse(localStorage.getItem(VISTAS) ?? '[]') as string[]);
  private consulta?: Subscription;

  readonly alertas = signal<Alerta[]>([]);
  readonly sinVer = computed(() => this.alertas().filter((a) => !this.vistas().includes(a.clave)).length);

  iniciar(destruir: DestroyRef): void {
    this.consulta?.unsubscribe();
    this.alertas.set([]);
    this.consulta = timer(0, 60_000)
      .pipe(switchMap(() => this.http.get<Alerta[]>('/api/estudiante/alertas').pipe(catchError(() => EMPTY))))
      .subscribe((lista) => this.alertas.set(lista));
    destruir.onDestroy(() => this.consulta?.unsubscribe());
  }

  marcarVistas(): void {
    const claves = this.alertas().map((a) => a.clave);
    localStorage.setItem(VISTAS, JSON.stringify(claves));
    this.vistas.set(claves);
  }
}
