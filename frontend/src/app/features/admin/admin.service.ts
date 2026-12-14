import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import {
  Carrera,
  ConvenioAdmin,
  ConvocatoriaAdmin,
  DatosConvenio,
  DatosConvocatoria,
  Indicadores,
  Reporte,
} from '../../shared/models/admin.model';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);

  convocatorias(): Observable<ConvocatoriaAdmin[]> {
    return this.http.get<ConvocatoriaAdmin[]>('/api/admin/convocatorias');
  }

  guardarConvocatoria(id: number | null, datos: DatosConvocatoria): Observable<ConvocatoriaAdmin> {
    const base = '/api/admin/convocatorias';
    return id
      ? this.http.put<ConvocatoriaAdmin>(`${base}/${id}`, datos)
      : this.http.post<ConvocatoriaAdmin>(base, datos);
  }

  accionConvocatoria(
    id: number,
    accion: 'publicar' | 'cerrar' | 'duplicar',
  ): Observable<ConvocatoriaAdmin> {
    return this.http.post<ConvocatoriaAdmin>(`/api/admin/convocatorias/${id}/${accion}`, null);
  }

  eliminarConvocatoria(id: number): Observable<void> {
    return this.http.delete<void>(`/api/admin/convocatorias/${id}`);
  }

  convenios(): Observable<ConvenioAdmin[]> {
    return this.http.get<ConvenioAdmin[]>('/api/admin/convenios');
  }

  guardarConvenio(id: number | null, datos: DatosConvenio): Observable<ConvenioAdmin> {
    const base = '/api/admin/convenios';
    return id
      ? this.http.put<ConvenioAdmin>(`${base}/${id}`, datos)
      : this.http.post<ConvenioAdmin>(base, datos);
  }

  subirImagen(convenioId: number, jpeg: Blob): Observable<void> {
    const cuerpo = new FormData();
    cuerpo.append('archivo', jpeg, 'imagen.jpg');
    return this.http.post<void>(`/api/admin/convenios/${convenioId}/imagen`, cuerpo);
  }

  carreras(): Observable<Carrera[]> {
    return this.http.get<Carrera[]>('/api/admin/carreras');
  }

  agregarCarrera(nombre: string): Observable<Carrera> {
    return this.http.post<Carrera>('/api/admin/carreras', { nombre });
  }

  eliminarCarrera(id: number): Observable<void> {
    return this.http.delete<void>(`/api/admin/carreras/${id}`);
  }

  indicadores(): Observable<Indicadores> {
    return this.http.get<Indicadores>('/api/admin/reportes/indicadores');
  }

  reporte(): Observable<Reporte> {
    return this.http.get<Reporte>('/api/admin/reportes');
  }
}
