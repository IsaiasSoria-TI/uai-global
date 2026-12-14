import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { Rol } from '../auth/auth.models';
import { AuthService } from '../auth/auth.service';

export function roleGuard(rol: Rol): CanActivateFn {
  return () => {
    const router = inject(Router);
    const usuario = inject(AuthService).usuario();
    if (!usuario) {
      return router.createUrlTree(['/login']);
    }
    return usuario.rol === rol ? true : router.createUrlTree(['/acceso-denegado']);
  };
}
