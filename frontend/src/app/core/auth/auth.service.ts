import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

import { LoginRequest, Rol, Sesion } from './auth.models';

const CLAVE = 'uai.sesion';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly sesion = signal<Sesion | null>(leerSesion());

  readonly usuario = computed(() => this.sesion()?.usuario ?? null);

  login(datos: LoginRequest): Observable<Sesion> {
    return this.http.post<Sesion>('/api/auth/login', datos).pipe(
      tap((sesion) => {
        sessionStorage.setItem(CLAVE, JSON.stringify(sesion));
        this.sesion.set(sesion);
      }),
    );
  }

  logout(): void {
    sessionStorage.removeItem(CLAVE);
    this.sesion.set(null);
    void this.router.navigate(['/login']);
  }

  /** Token vigente, o null si no hay sesión o ya expiró. */
  token(): string | null {
    const sesion = this.sesion();
    return sesion && vigente(sesion) ? sesion.token : null;
  }

  rutaInicial(rol: Rol): string {
    return rol === 'ADMIN' ? '/admin/panel' : '/estudiante/convocatorias';
  }
}

function vigente(sesion: Sesion): boolean {
  return Date.parse(sesion.expiraEn) > Date.now();
}

function leerSesion(): Sesion | null {
  try {
    const guardada = sessionStorage.getItem(CLAVE);
    const sesion = guardada ? (JSON.parse(guardada) as Sesion) : null;
    return sesion && vigente(sesion) ? sesion : null;
  } catch {
    return null;
  }
}
