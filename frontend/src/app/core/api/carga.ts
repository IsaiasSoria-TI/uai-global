import { signal } from '@angular/core';
import { Observable, Subscription } from 'rxjs';

/** Estado de una consulta: datos, carga y error, con posibilidad de reintentar. */
export function crearCarga<T>(fuente: () => Observable<T>, inicial: T) {
  const datos = signal<T>(inicial);
  const cargando = signal(true);
  const error = signal(false);
  let actual: Subscription | undefined;

  const cargar = (): void => {
    actual?.unsubscribe();
    cargando.set(true);
    error.set(false);
    actual = fuente().subscribe({
      next: (valor) => {
        datos.set(valor);
        cargando.set(false);
      },
      error: () => {
        error.set(true);
        cargando.set(false);
      },
    });
  };

  return { datos, cargando, error, cargar };
}
