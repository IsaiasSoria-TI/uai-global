import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router, UrlTree } from '@angular/router';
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
      tap((sesion) => this.guardar(sesion)),
    );
  }

  logout(): void {
    this.olvidar();
    void this.router.navigate(['/login']);
  }

  /** Cierra una sesión vencida y recuerda a dónde volver. Devuelve la ruta del login. */
  expirar(returnUrl: string): UrlTree {
    const habiaSesion = this.sesion() !== null;
    this.olvidar();
    return this.router.createUrlTree(['/login'], {
      queryParams: habiaSesion ? { expirada: 1, returnUrl } : { returnUrl },
    });
  }

  claveCambiada(): void {
    const sesion = this.sesion();
    if (sesion) {
      this.guardar({ ...sesion, usuario: { ...sesion.usuario, claveTemporal: false } });
    }
  }

  private guardar(sesion: Sesion): void {
    sessionStorage.setItem(CLAVE, JSON.stringify(sesion));
    this.sesion.set(sesion);
  }

  private olvidar(): void {
    sessionStorage.removeItem(CLAVE);
    this.sesion.set(null);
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
    // Se conserva aunque haya vencido, para avisar "Tu sesión expiró".
    return sesion;
  } catch {
    return null;
  }
}
