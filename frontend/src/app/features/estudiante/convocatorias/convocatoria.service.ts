import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { ConvocatoriaResumen } from '../../../shared/models/convocatoria.model';

@Injectable({ providedIn: 'root' })
export class ConvocatoriaService {
  private readonly http = inject(HttpClient);

  listar(): Observable<ConvocatoriaResumen[]> {
    return this.http.get<ConvocatoriaResumen[]>('/api/convocatorias');
  }
}
