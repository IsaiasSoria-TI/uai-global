import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Catalogos, Convocatoria } from '../../../shared/models/convocatoria.model';

@Injectable({ providedIn: 'root' })
export class ConvocatoriaService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Convocatoria[]> {
    return this.http.get<Convocatoria[]>('/api/convocatorias');
  }

  detalle(id: string | number): Observable<Convocatoria> {
    return this.http.get<Convocatoria>(`/api/convocatorias/${id}`);
  }

  catalogos(): Observable<Catalogos> {
    return this.http.get<Catalogos>('/api/convocatorias/catalogos');
  }
}
