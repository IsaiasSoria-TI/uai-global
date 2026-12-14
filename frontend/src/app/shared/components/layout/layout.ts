import { Component, computed, DestroyRef, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { PopoverModule } from 'primeng/popover';

import { AlertasService, ICONOS_ALERTA } from '../../../core/alertas/alertas.service';

import { AuthService } from '../../../core/auth/auth.service';
import { Logo } from '../logo/logo';

interface Enlace {
  ruta: string;
  texto: string;
  icono: string;
}

const ESTUDIANTE: Enlace[] = [
  { ruta: '/estudiante/convocatorias', texto: 'Convocatorias', icono: 'pi-globe' },
  { ruta: '/estudiante/calculadora', texto: 'Calculadora', icono: 'pi-calculator' },
  { ruta: '/estudiante/expediente', texto: 'Mi expediente', icono: 'pi-folder-open' },
];

const ADMIN: Enlace[] = [
  { ruta: '/admin/panel', texto: 'Panel', icono: 'pi-chart-bar' },
  { ruta: '/admin/convocatorias', texto: 'Convocatorias', icono: 'pi-megaphone' },
  { ruta: '/admin/convenios', texto: 'Convenios', icono: 'pi-building-columns' },
  { ruta: '/admin/postulaciones', texto: 'Postulaciones', icono: 'pi-inbox' },
  { ruta: '/admin/carreras', texto: 'Carreras', icono: 'pi-graduation-cap' },
  { ruta: '/admin/reportes', texto: 'Reportes', icono: 'pi-chart-pie' },
];

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ButtonModule, PopoverModule, Logo],
  templateUrl: './layout.html',
})
export class Layout {
  protected readonly auth = inject(AuthService);
  protected readonly alertas = inject(AlertasService);
  protected readonly iconos = ICONOS_ALERTA;
  protected readonly esAdmin = computed(() => this.auth.usuario()?.rol === 'ADMIN');
  protected readonly enlacesEstudiante = ESTUDIANTE;
  protected readonly enlacesAdmin = ADMIN;
  protected readonly anio = new Date().getFullYear();

  constructor() {
    if (this.auth.usuario()?.rol === 'ESTUDIANTE') {
      this.alertas.iniciar(inject(DestroyRef));
    }
  }

  protected saltarAlContenido(contenido: HTMLElement): void {
    contenido.focus();
    contenido.scrollIntoView();
  }
}
