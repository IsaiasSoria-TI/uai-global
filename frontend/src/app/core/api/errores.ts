import { HttpErrorResponse } from '@angular/common/http';

/** Mensaje en español que se puede mostrar; nunca expone detalles internos. */
export function mensajeError(error: HttpErrorResponse, porDefecto = 'No se pudo completar la operación.'): string {
  if (error.status === 0) {
    return 'No hay conexión con el servidor.';
  }
  if (error.status >= 500) {
    return porDefecto;
  }
  const cuerpo = error.error as { mensaje?: string; errores?: Record<string, string> } | null;
  const detalle = Object.values(cuerpo?.errores ?? {});
  return detalle.length ? detalle.join('. ') : (cuerpo?.mensaje ?? porDefecto);
}
