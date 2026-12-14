import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Convocatoria } from '../../../shared/models/convocatoria.model';
import {
  EstadoPostulacion,
  Formato,
  PostulacionAdmin,
} from '../../../shared/models/postulacion.model';

@Injectable({ providedIn: 'root' })
export class RevisionService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/admin/postulaciones';

  listar(): Observable<PostulacionAdmin[]> {
    return this.http.get<PostulacionAdmin[]>(this.base);
  }

  cambiarEstado(
    id: number,
    estado: EstadoPostulacion,
    observacion: string,
  ): Observable<PostulacionAdmin> {
    return this.http.put<PostulacionAdmin>(`${this.base}/${id}/estado`, { estado, observacion });
  }

  urlDocumento(id: number, documentoId: number): string {
    return `${this.base}/${id}/documentos/${documentoId}/archivo`;
  }

  convocatorias(): Observable<Convocatoria[]> {
    return this.http.get<Convocatoria[]>('/api/convocatorias');
  }

  formatos(convocatoriaId: number): Observable<Formato[]> {
    return this.http.get<Formato[]>(`/api/convocatorias/${convocatoriaId}/formatos`);
  }

  /** Un PDF o un enlace, no ambos. */
  agregarFormato(
    convocatoriaId: number,
    nombre: string,
    url: string,
    archivo: File | null,
  ): Observable<Formato> {
    const datos = new FormData();
    datos.append('nombre', nombre);
    if (url) {
      datos.append('url', url);
    }
    if (archivo) {
      datos.append('archivo', archivo);
    }
    return this.http.post<Formato>(`/api/admin/convocatorias/${convocatoriaId}/formatos`, datos);
  }

  eliminarFormato(id: number): Observable<void> {
    return this.http.delete<void>(`/api/admin/formatos/${id}`);
  }
}
