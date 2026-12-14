import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { ButtonModule } from 'primeng/button';
import { MessageModule } from 'primeng/message';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';

import { ConvocatoriaResumen } from '../../../shared/models/convocatoria.model';
import { ConvocatoriaService } from './convocatoria.service';

@Component({
  selector: 'app-convocatorias',
  imports: [DatePipe, ButtonModule, MessageModule, TableModule, TagModule],
  templateUrl: './convocatorias.html',
})
export class Convocatorias implements OnInit {
  private readonly service = inject(ConvocatoriaService);

  protected readonly convocatorias = signal<ConvocatoriaResumen[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal(false);

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set(false);
    this.service.listar().subscribe({
      next: (datos) => {
        this.convocatorias.set(datos);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set(true);
        this.cargando.set(false);
      },
    });
  }
}
