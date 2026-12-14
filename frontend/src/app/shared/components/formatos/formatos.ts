import { Component, inject, input } from '@angular/core';

import { DescargaService } from '../../../core/api/descarga.service';
import { Formato } from '../../models/postulacion.model';

/** Formatos descargables de una convocatoria. */
@Component({
  selector: 'app-formatos',
  template: `
    @if (formatos().length) {
      <ul class="flex flex-col text-sm">
        @for (f of formatos(); track f.id) {
          <li>
            @if (f.url) {
              <a
                [href]="f.url"
                target="_blank"
                rel="noopener noreferrer"
                class="inline-block py-1.5 font-semibold wrap-anywhere text-primary hover:underline"
              >
                <i class="pi pi-external-link mr-2" aria-hidden="true"></i>{{ f.nombre }}
              </a>
            } @else {
              <button
                type="button"
                class="cursor-pointer py-1.5 text-left font-semibold wrap-anywhere text-primary hover:underline"
                (click)="bajar(f)"
              >
                <i class="pi pi-download mr-2" aria-hidden="true"></i>{{ f.nombre }} (PDF)
              </button>
            }
          </li>
        }
      </ul>
    } @else {
      <p class="text-sm text-slate-500">La oficina de convenios aún no publicó formatos.</p>
    }
  `,
})
export class Formatos {
  private readonly descargas = inject(DescargaService);

  readonly formatos = input.required<Formato[]>();

  protected bajar(f: Formato): void {
    this.descargas.descargar(
      `/api/convocatorias/${f.convocatoriaId}/formatos/${f.id}/archivo`,
      `${f.nombre}.pdf`,
    );
  }
}
