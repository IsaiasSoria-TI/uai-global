import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PasswordModule } from 'primeng/password';

import { Usuario } from '../../../core/auth/auth.models';
import { AuthService } from '../../../core/auth/auth.service';
import '../../../core/theme/autofocus';
import { mensajeError } from '../../../core/api/errores';
import { enfocarPrimerError } from '../../../shared/utils/formulario';
import { Logo } from '../../../shared/components/logo/logo';

/** Se define en angular.json: solo en desarrollo. Con `false` las cuentas no llegan al archivo publicado. */
declare const MOSTRAR_CUENTAS_PRUEBA: boolean;

const CUENTAS_PRUEBA = MOSTRAR_CUENTAS_PRUEBA
  ? [
      { rol: 'Estudiante', email: 'estudiante@uai.test', password: 'Prueba2026!' },
      { rol: 'Administrador', email: 'admin@ejemplo.edu.pe', password: 'Prueba2026!' },
    ]
  : [];

@Component({
  selector: 'app-login',
  imports: [
    ReactiveFormsModule,
    ButtonModule,
    InputTextModule,
    MessageModule,
    PasswordModule,
    Logo,
  ],
  templateUrl: './login.html',
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  // Parámetros de la URL
  readonly expirada = input<string>();
  readonly returnUrl = input<string>();

  protected readonly form = this.fb.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    password: ['', [Validators.required, Validators.maxLength(72)]],
  });
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly ayuda = signal(false);
  protected readonly cuentas = CUENTAS_PRUEBA;

  protected invalido(campo: 'email' | 'password'): boolean {
    const control = this.form.controls[campo];
    return control.invalid && control.touched;
  }

  protected usar({ email, password }: { email: string; password: string }): void {
    this.error.set(null);
    this.form.setValue({ email, password });
  }

  protected ingresar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      enfocarPrimerError();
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
    // Solo rutas internas del área del propio rol.
    const area = usuario.rol === 'ADMIN' ? '/admin/' : '/estudiante/';
    const url = this.returnUrl();
    return url?.startsWith(area) ? url : this.auth.rutaInicial(usuario.rol);
  }
}
