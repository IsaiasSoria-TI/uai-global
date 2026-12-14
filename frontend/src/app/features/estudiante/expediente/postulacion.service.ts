import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import {
  Documento,
  Elegibilidad,
  Formato,
  Postulacion,
} from '../../../shared/models/postulacion.model';

@Injectable({ providedIn: 'root' })
export class PostulacionService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/estudiante/postulaciones';

  elegibilidad(convocatoriaId: string | number): Observable<Elegibilidad> {
    return this.http.get<Elegibilidad>(
      `/api/estudiante/convocatorias/${convocatoriaId}/elegibilidad`,
    );
  }

  formatos(convocatoriaId: string | number): Observable<Formato[]> {
    return this.http.get<Formato[]>(`/api/convocatorias/${convocatoriaId}/formatos`);
  }

  mias(): Observable<Postulacion[]> {
    return this.http.get<Postulacion[]>(this.base);
  }

  postular(convocatoriaId: number): Observable<Postulacion> {
    return this.http.post<Postulacion>(this.base, { convocatoriaId });
  }

  enviar(id: number): Observable<Postulacion> {
    return this.http.post<Postulacion>(`${this.base}/${id}/enviar`, null);
  }

  subir(id: number, tipo: string, archivo: File): Observable<Documento> {
    const datos = new FormData();
    datos.append('tipo', tipo);
    datos.append('archivo', archivo);
    return this.http.post<Documento>(`${this.base}/${id}/documentos`, datos);
  }

  quitar(id: number, documentoId: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}/documentos/${documentoId}`);
  }

  urlDocumento(id: number, documentoId: number): string {
    return `${this.base}/${id}/documentos/${documentoId}/archivo`;
  }
}
