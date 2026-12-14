import { NgTemplateOutlet } from '@angular/common';
import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { DrawerModule } from 'primeng/drawer';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogPassThrough } from 'primeng/types/confirmdialog';
import { DrawerPassThrough } from 'primeng/types/drawer';

import { AlertasService } from '../../../core/alertas/alertas.service';

import { AuthService } from '../../../core/auth/auth.service';
import '../../../core/theme/autofocus';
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
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ButtonModule, ConfirmDialogModule, DrawerModule, NgTemplateOutlet, ToastModule, Logo],
  templateUrl: './layout.html',
})
export class Layout {
  protected readonly auth = inject(AuthService);
  protected readonly alertas = inject(AlertasService);
  protected readonly esAdmin = computed(() => this.auth.usuario()?.rol === 'ADMIN');
  protected readonly enlaces = computed(() => (this.esAdmin() ? ADMIN : ESTUDIANTE));
  /** Menú desplegable de celular y tableta. */
  protected readonly menu = signal(false);
  protected readonly cerrarClaro = {
    pcCloseButton: { root: { class: 'text-white! hover:bg-white/10!' } },
  } as DrawerPassThrough;
  protected readonly anio = new Date().getFullYear();
  /** PrimeNG no da nombre accesible a la «X» de la confirmación. */
  protected readonly textoCerrar = {
    pcCloseButton: { root: { 'aria-label': 'Cerrar' } },
  } as ConfirmDialogPassThrough;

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
