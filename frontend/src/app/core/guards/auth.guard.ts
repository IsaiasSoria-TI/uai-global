import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from '../auth/auth.service';

// Los guards solo ordenan la navegación; los permisos reales los valida el backend.
export const authGuard: CanActivateFn = (_ruta, estado) => {
  const auth = inject(AuthService);
  return auth.token() ? true : auth.expirar(estado.url);
};

export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const usuario = auth.usuario();
  return auth.token() && usuario
    ? inject(Router).createUrlTree([auth.rutaInicial(usuario.rol)])
    : true;
};
