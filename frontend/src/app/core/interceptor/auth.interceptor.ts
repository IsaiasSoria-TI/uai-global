import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../auth/auth.service';

const PUBLICAS = ['/api/auth/'];

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith('/api/') || PUBLICAS.some((ruta) => req.url.startsWith(ruta))) {
    return next(req);
  }

  const auth = inject(AuthService);
  const router = inject(Router);
  const token = auth.token();
  const peticion = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(peticion).pipe(
    catchError((error: HttpErrorResponse) => {
      // Varias peticiones pueden fallar a la vez: solo la primera encuentra la sesión y redirige.
      if (error.status === 401 && auth.usuario() && auth.token() === token) {
        void router.navigateByUrl(auth.expirar(router.url));
      }
      return throwError(() => error);
    }),
  );
};
