import { Routes } from '@angular/router';

import { authGuard, guestGuard } from './core/guards/auth.guard';
import { pantallasDe } from './core/guards/precarga';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    title: 'Iniciar sesión',
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'login',
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./shared/components/layout/layout').then((m) => m.Layout),
    children: [
      {
        path: 'acceso-denegado',
        title: 'Acceso denegado',
        data: { codigo: '403' },
        loadComponent: () => import('./features/errores/errores').then((m) => m.PaginaError),
      },
      {
        path: 'estudiante',
        canActivate: [roleGuard('ESTUDIANTE')],
        children: pantallasDe('ESTUDIANTE', [
          { path: '', pathMatch: 'full', redirectTo: 'convocatorias' },
          {
            path: 'convocatorias',
            title: 'Convocatorias',
            loadComponent: () =>
              import('./features/estudiante/convocatorias/convocatorias').then(
                (m) => m.Convocatorias,
              ),
          },
          {
            path: 'convocatorias/:id',
            title: 'Detalle de convocatoria',
            loadComponent: () =>
              import('./features/estudiante/detalle/detalle').then((m) => m.Detalle),
          },
          {
            path: 'calculadora',
            title: 'Calculadora',
            loadComponent: () =>
              import('./features/estudiante/calculadora/calculadora').then((m) => m.Calculadora),
          },
          {
            path: 'expediente',
            title: 'Mi expediente',
            loadComponent: () =>
              import('./features/estudiante/expediente/expediente').then((m) => m.Expediente),
          },
        ]),
      },
      {
        path: 'admin',
        canActivate: [roleGuard('ADMIN')],
        children: pantallasDe('ADMIN', [
          { path: '', pathMatch: 'full', redirectTo: 'panel' },
          {
            path: 'panel',
            title: 'Panel',
            loadComponent: () => import('./features/admin/panel/panel').then((m) => m.Panel),
          },
          {
            path: 'convocatorias',
            title: 'Administrar convocatorias',
            loadComponent: () =>
              import('./features/admin/convocatorias/convocatorias').then(
                (m) => m.AdminConvocatorias,
              ),
          },
          {
            path: 'convenios',
            title: 'Convenios',
            loadComponent: () =>
              import('./features/admin/convenios/convenios').then((m) => m.Convenios),
          },
          {
            path: 'carreras',
            title: 'Carreras',
            loadComponent: () =>
              import('./features/admin/carreras/carreras').then((m) => m.Carreras),
          },
          {
            path: 'reportes',
            title: 'Reportes',
            loadComponent: () =>
              import('./features/admin/reportes/reportes').then((m) => m.Reportes),
          },
          {
            path: 'postulaciones',
            title: 'Postulaciones',
            loadComponent: () =>
              import('./features/admin/postulaciones/postulaciones').then((m) => m.Postulaciones),
          },
        ]),
      },
    ],
  },
  {
    path: '**',
    title: 'Página no encontrada',
    data: { codigo: '404' },
    loadComponent: () => import('./features/errores/errores').then((m) => m.PaginaError),
  },
];
