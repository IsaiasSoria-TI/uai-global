import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PasswordModule } from 'primeng/password';

import { Usuario } from '../../../core/auth/auth.models';
import { AuthService } from '../../../core/auth/auth.service';
import { mensajeError } from '../../../core/api/errores';
import { PanelMarca } from '../../../shared/components/panel-marca/panel-marca';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink, ButtonModule, InputTextModule, MessageModule, PasswordModule, PanelMarca],
  templateUrl: './login.html',
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  // Parámetros de la URL
  readonly expirada = input<string>();
  readonly returnUrl = input<string>();
  readonly registrado = input<string>();

  protected readonly form = this.fb.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    password: ['', [Validators.required, Validators.maxLength(72)]],
  });
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly ayuda = signal(false);

  protected invalido(campo: 'email' | 'password'): boolean {
    const control = this.form.controls[campo];
    return control.invalid && control.touched;
  }

  protected ingresar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.cargando.set(true);
    this.error.set(null);

    this.auth.login(this.form.getRawValue()).subscribe({
      next: ({ usuario }) => void this.router.navigateByUrl(this.destino(usuario)),
      error: (e: HttpErrorResponse) => {
        this.cargando.set(false);
        this.error.set(
          e.status === 401
            ? 'Correo o contraseña incorrectos.'
            : mensajeError(e, 'No se pudo iniciar sesión. Inténtelo de nuevo.'),
        );
      },
    });
  }

  private destino(usuario: Usuario): string {
    if (usuario.claveTemporal) {
      return '/perfil';
    }
    // Solo rutas internas del área del propio rol.
    const area = usuario.rol === 'ADMIN' ? '/admin/' : '/estudiante/';
    const url = this.returnUrl();
    return url && (url.startsWith(area) || url === '/perfil') ? url : this.auth.rutaInicial(usuario.rol);
  }
}
