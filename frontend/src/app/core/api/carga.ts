import { HttpErrorResponse } from '@angular/common/http';
import { signal } from '@angular/core';
import { Observable, Subscription } from 'rxjs';

/** Estado de una consulta: datos, carga y error, con posibilidad de reintentar. */
export function crearCarga<T>(fuente: () => Observable<T>, inicial: T) {
  const datos = signal<T>(inicial);
  const cargando = signal(true);
  const error = signal(false);
  /** El error es un 404: no es un fallo de conexión. */
  const noEncontrado = signal(false);
  let actual: Subscription | undefined;

  const cargar = (): void => {
    actual?.unsubscribe();
    cargando.set(true);
    error.set(false);
    noEncontrado.set(false);
    actual = fuente().subscribe({
      next: (valor) => {
        datos.set(valor);
        cargando.set(false);
      },
      error: (e: HttpErrorResponse) => {
        noEncontrado.set(e.status === 404);
        error.set(true);
        cargando.set(false);
      },
    });
  };

  return { datos, cargando, error, noEncontrado, cargar };
}
