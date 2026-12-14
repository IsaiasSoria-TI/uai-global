import { inject, Injectable } from '@angular/core';
import { NavigationError, PreloadingStrategy, Route, Routes } from '@angular/router';
import { EMPTY, Observable } from 'rxjs';

import { AuthService } from '../auth/auth.service';
import { Rol } from '../auth/auth.models';

/** Marca las pantallas de un rol para precargarlas solo a quien puede abrirlas. */
export function pantallasDe(rol: Rol, rutas: Routes): Routes {
  return rutas.map((ruta) => ({ ...ruta, data: { ...ruta.data, precarga: rol } }));
}

/** Descarga en segundo plano las pantallas del rol con sesión: cambiar de sección es inmediato. */
@Injectable({ providedIn: 'root' })
export class PrecargaPorRol implements PreloadingStrategy {
  private readonly auth = inject(AuthService);

  preload(ruta: Route, cargar: () => Observable<unknown>): Observable<unknown> {
    const rol = ruta.data?.['precarga'];
    return !rol || rol === this.auth.usuario()?.rol ? cargar() : EMPTY;
  }
}

const RECARGA = 'uai.recarga';

/** Tras publicar una versión, una pestaña abierta pide archivos que ya no existen: se recarga una vez. */
export function recargarSiCambioLaVersion(error: NavigationError): void {
  const falloDescarga = /dynamically imported module|importing a module script failed/i.test(
    String(error.error?.message),
  );
  const ultima = Number(sessionStorage.getItem(RECARGA) ?? 0);
  if (falloDescarga && Date.now() - ultima > 60_000) {
    sessionStorage.setItem(RECARGA, String(Date.now()));
    location.assign(error.url);
  }
}
