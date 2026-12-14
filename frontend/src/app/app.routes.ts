import { Routes } from '@angular/router';

import { authGuard, guestGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    title: 'Iniciar sesión',
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },
  {
    path: 'registro',
    title: 'Crear cuenta',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/registro/registro').then((m) => m.Registro),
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
        path: 'perfil',
        title: 'Mi perfil',
        loadComponent: () => import('./features/perfil/perfil').then((m) => m.Perfil),
      },
      {
        path: 'acceso-denegado',
        title: 'Acceso denegado',
        data: { codigo: '403' },
        loadComponent: () => import('./features/errores/errores').then((m) => m.PaginaError),
      },
      {
        path: 'estudiante',
        canActivate: [roleGuard('ESTUDIANTE')],
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'convocatorias' },
          {
            path: 'convocatorias',
            loadComponent: () =>
              import('./features/estudiante/convocatorias/convocatorias').then((m) => m.Convocatorias),
          },
          {
            path: 'convocatorias/:id',
            loadComponent: () => import('./features/estudiante/detalle/detalle').then((m) => m.Detalle),
          },
          {
            path: 'calculadora',
            loadComponent: () =>
              import('./features/estudiante/calculadora/calculadora').then((m) => m.Calculadora),
          },
          {
            path: 'expediente',
            loadComponent: () =>
              import('./features/estudiante/expediente/expediente').then((m) => m.Expediente),
          },
        ],
      },
      {
        path: 'admin',
        canActivate: [roleGuard('ADMIN')],
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'panel' },
          {
            path: 'panel',
            loadComponent: () => import('./features/admin/panel/panel').then((m) => m.Panel),
          },
          {
            path: 'convocatorias',
            loadComponent: () =>
              import('./features/admin/convocatorias/convocatorias').then((m) => m.AdminConvocatorias),
          },
          {
            path: 'estudiantes',
            title: 'Estudiantes',
            loadComponent: () =>
              import('./features/admin/estudiantes/estudiantes').then((m) => m.Estudiantes),
          },
          {
            path: 'postulaciones',
            loadComponent: () =>
              import('./features/admin/postulaciones/postulaciones').then((m) => m.Postulaciones),
          },
        ],
      },
    ],
  },
  {
    path: '**',
    title: 'Página no encontrada',
    loadComponent: () => import('./features/errores/errores').then((m) => m.PaginaError),
  },
];
