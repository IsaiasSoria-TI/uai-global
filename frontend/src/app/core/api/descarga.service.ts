import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { MessageService } from 'primeng/api';

import { mensajeError } from './errores';

/** Descarga archivos protegidos: pasa por HttpClient para que viaje el token. */
@Injectable({ providedIn: 'root' })
export class DescargaService {
  private readonly http = inject(HttpClient);
  private readonly toast = inject(MessageService);

  descargar(url: string, nombre: string): void {
    this.http.get(url, { responseType: 'blob' }).subscribe({
      next: (archivo) => {
        const enlace = document.createElement('a');
        enlace.href = URL.createObjectURL(archivo);
        enlace.download = nombre;
        enlace.click();
        setTimeout(() => URL.revokeObjectURL(enlace.href), 10_000);
      },
      error: (e: HttpErrorResponse) =>
        this.toast.add({
          severity: 'error',
          summary: mensajeError(e, 'No se pudo descargar el archivo.'),
        }),
    });
  }
}
