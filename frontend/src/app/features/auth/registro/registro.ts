import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { InputNumberModule } from 'primeng/inputnumber';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PasswordModule } from 'primeng/password';
import { SelectModule } from 'primeng/select';
import { forkJoin } from 'rxjs';

import { NIVELES, Nivel, Registro as DatosRegistro } from '../../../core/auth/auth.models';
import { crearCarga } from '../../../core/api/carga';
import { mensajeError } from '../../../core/api/errores';
import { Estado } from '../../../shared/components/estado/estado';
import { PanelMarca } from '../../../shared/components/panel-marca/panel-marca';

interface Opcion {
  id: number;
  nombre: string;
}

@Component({
  selector: 'app-registro',
  imports: [ReactiveFormsModule, RouterLink, ButtonModule, InputNumberModule, InputTextModule, MessageModule,
    PasswordModule, SelectModule, Estado, PanelMarca],
  templateUrl: './registro.html',
})
export class Registro implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly niveles = NIVELES;
  protected readonly opciones = crearCarga(
    () =>
      forkJoin({
        sedes: this.http.get<Opcion[]>('/api/publico/sedes'),
        carreras: this.http.get<Opcion[]>('/api/publico/carreras'),
        config: this.http.get<{ dominioCorreo: string }>('/api/publico/configuracion'),
      }),
    { sedes: [], carreras: [], config: { dominioCorreo: '' } },
  );

  protected readonly form = this.fb.group({
    nombres: ['', [Validators.required, Validators.maxLength(100)]],
    apellidos: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    password: ['', [Validators.required, Validators.pattern(/^(?=.*\p{L})(?=.*\d).{8,72}$/u)]],
    confirmacion: ['', Validators.required],
    sedeId: [null as number | null, Validators.required],
    carreraId: [null as number | null, Validators.required],
    nivel: [null as Nivel | null, Validators.required],
    ciclo: [null as number | null, [Validators.required, Validators.min(1), Validators.max(14)]],
  });
  protected readonly guardando = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.opciones.cargar();
  }

  protected invalido(campo: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[campo];
    return control.invalid && control.touched;
  }

  protected noCoincide(): boolean {
    const { password, confirmacion } = this.form.getRawValue();
    return this.form.controls.confirmacion.touched && password !== confirmacion;
  }

  protected registrar(): void {
    if (this.form.invalid || this.noCoincide()) {
      this.form.markAllAsTouched();
      return;
    }
    this.guardando.set(true);
    this.error.set(null);
    this.http.post<void>('/api/auth/registro', this.form.getRawValue() as DatosRegistro).subscribe({
      next: () => void this.router.navigate(['/login'], { queryParams: { registrado: 1 } }),
      error: (e: HttpErrorResponse) => {
        this.guardando.set(false);
        this.error.set(mensajeError(e, 'No se pudo crear la cuenta.'));
      },
    });
  }
}
