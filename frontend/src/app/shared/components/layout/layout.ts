import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ButtonModule } from 'primeng/button';

import { AuthService } from '../../../core/auth/auth.service';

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
  { ruta: '/admin/estudiantes', texto: 'Estudiantes', icono: 'pi-users' },
  { ruta: '/admin/carreras', texto: 'Carreras', icono: 'pi-graduation-cap' },
  { ruta: '/admin/reportes', texto: 'Reportes', icono: 'pi-chart-pie' },
];

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ButtonModule],
  templateUrl: './layout.html',
})
export class Layout {
  protected readonly auth = inject(AuthService);
  protected readonly esAdmin = computed(() => this.auth.usuario()?.rol === 'ADMIN');
  protected readonly enlacesEstudiante = ESTUDIANTE;
  protected readonly enlacesAdmin = ADMIN;
  protected readonly anio = new Date().getFullYear();

  protected saltarAlContenido(contenido: HTMLElement): void {
    contenido.focus();
    contenido.scrollIntoView();
  }
}
