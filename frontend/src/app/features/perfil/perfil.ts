import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputNumberModule } from 'primeng/inputnumber';
import { MessageModule } from 'primeng/message';
import { PasswordModule } from 'primeng/password';
import { SelectModule } from 'primeng/select';
import { tap } from 'rxjs';

import { Nivel, NIVELES, Perfil as DatosPerfil } from '../../core/auth/auth.models';
import { AuthService } from '../../core/auth/auth.service';
import { crearCarga } from '../../core/api/carga';
import { mensajeError } from '../../core/api/errores';
import { Estado } from '../../shared/components/estado/estado';

@Component({
  selector: 'app-perfil',
  imports: [ReactiveFormsModule, ButtonModule, InputNumberModule, MessageModule, PasswordModule, SelectModule, Estado],
  templateUrl: './perfil.html',
})
export class Perfil implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly toast = inject(MessageService);
  protected readonly auth = inject(AuthService);

  protected readonly niveles = NIVELES;
  protected readonly academico = this.fb.group({
    nivel: [null as Nivel | null, Validators.required],
    ciclo: [null as number | null, [Validators.required, Validators.min(1), Validators.max(14)]],
  });
  protected readonly clave = this.fb.group({
    actual: ['', Validators.required],
    nueva: ['', [Validators.required, Validators.pattern(/^(?=.*\p{L})(?=.*\d).{8,72}$/u)]],
    confirmacion: ['', Validators.required],
  });
  protected readonly guardandoDatos = signal(false);
  protected readonly guardandoClave = signal(false);
  protected readonly perfil = crearCarga<DatosPerfil | null>(
    () =>
      this.http
        .get<DatosPerfil>('/api/perfil')
        .pipe(tap((p) => this.academico.setValue({ nivel: p.nivel, ciclo: p.ciclo }))),
    null,
  );

  ngOnInit(): void {
    this.perfil.cargar();
  }

  protected noCoincide(): boolean {
    const { nueva, confirmacion } = this.clave.getRawValue();
    return this.clave.controls.confirmacion.touched && nueva !== confirmacion;
  }

  protected guardarDatos(): void {
    if (this.academico.invalid) {
      this.academico.markAllAsTouched();
      return;
    }
    this.guardandoDatos.set(true);
    this.http.put<DatosPerfil>('/api/perfil', this.academico.getRawValue()).subscribe({
      next: (p) => {
        this.perfil.datos.set(p);
        this.guardandoDatos.set(false);
        this.toast.add({ severity: 'success', summary: 'Datos actualizados' });
      },
      error: (e: HttpErrorResponse) => {
        this.guardandoDatos.set(false);
        this.toast.add({ severity: 'error', summary: mensajeError(e) });
      },
    });
  }

  protected cambiarClave(): void {
    if (this.clave.invalid || this.noCoincide()) {
      this.clave.markAllAsTouched();
      return;
    }
    const { actual, nueva } = this.clave.getRawValue();
    this.guardandoClave.set(true);
    this.http.put<void>('/api/perfil/clave', { actual, nueva }).subscribe({
      next: () => {
        this.guardandoClave.set(false);
        this.clave.reset();
        this.auth.claveCambiada();
        this.toast.add({ severity: 'success', summary: 'Contraseña actualizada' });
      },
      error: (e: HttpErrorResponse) => {
        this.guardandoClave.set(false);
        this.toast.add({ severity: 'error', summary: mensajeError(e) });
      },
    });
  }
}
