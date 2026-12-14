import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input, OnInit, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputNumberModule } from 'primeng/inputnumber';
import { InputTextModule } from 'primeng/inputtext';
import { MultiSelectModule } from 'primeng/multiselect';
import { SelectModule } from 'primeng/select';
import { TextareaModule } from 'primeng/textarea';
import { ToggleSwitchModule } from 'primeng/toggleswitch';

import { mensajeError } from '../../../core/api/errores';
import {
  Carrera,
  ConvenioAdmin,
  ConvocatoriaAdmin,
  DatosConvocatoria,
} from '../../../shared/models/admin.model';
import {
  IMAGEN_POR_DEFECTO,
  Modalidad,
  MODALIDADES,
  Nivel,
  NIVELES,
} from '../../../shared/models/convocatoria.model';
import { enfocarPrimerError } from '../../../shared/utils/formulario';
import { AdminService } from '../admin.service';

@Component({
  selector: 'app-formulario-convocatoria',
  imports: [
    ReactiveFormsModule,
    ButtonModule,
    InputNumberModule,
    InputTextModule,
    MultiSelectModule,
    SelectModule,
    TextareaModule,
    ToggleSwitchModule,
  ],
  templateUrl: './formulario-convocatoria.html',
})
export class FormularioConvocatoria implements OnInit {
  private readonly service = inject(AdminService);
  private readonly toast = inject(MessageService);
  private readonly fb = inject(FormBuilder);

  readonly convocatoria = input<ConvocatoriaAdmin | null>(null);
  readonly convenios = input.required<ConvenioAdmin[]>();
  readonly carreras = input.required<Carrera[]>();
  readonly guardada = output<void>();
  readonly cancelar = output<void>();

  protected readonly niveles = NIVELES;
  protected readonly modalidades = Object.entries(MODALIDADES).map(([value, label]) => ({
    value,
    label,
  }));
  protected readonly guardando = signal(false);
  protected readonly elegido = signal<number | null>(null);
  protected readonly vistaPrevia = computed(
    () => this.convenios().find((c) => c.id === this.elegido()) ?? null,
  );
  protected readonly opcionesConvenio = computed(() =>
    this.convenios().map((c) => ({
      value: c.id,
      label: `${c.codigo} · ${c.universidad}${c.activo ? '' : ' (inactivo)'}`,
    })),
  );

  protected readonly formulario = this.fb.group({
    convenioId: this.fb.control<number | null>(null, Validators.required),
    titulo: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(150)]),
    descripcion: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(1000)]),
    periodo: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(20)]),
    vacantes: this.fb.control<number | null>(1, [Validators.required, Validators.min(1)]),
    fechaInicioPostulacion: this.fb.nonNullable.control('', Validators.required),
    fechaCierrePostulacion: this.fb.nonNullable.control('', Validators.required),
    carreraIds: this.fb.nonNullable.control<number[]>([]),
    duracionMeses: this.fb.control<number | null>(5, [
      Validators.required,
      Validators.min(1),
      Validators.max(24),
    ]),
    nivel: this.fb.nonNullable.control<Nivel>('PREGRADO'),
    modalidad: this.fb.nonNullable.control<Modalidad>('PRESENCIAL'),
    dobleTitulacion: this.fb.nonNullable.control(false),
    cicloMinimo: this.fb.control<number | null>(null),
    idiomaRequerido: this.fb.control<string | null>(null),
    requisitosAcademicos: this.fb.control<string | null>(null),
    rutaConvalidacion: this.fb.control<string | null>(null),
  });

  constructor() {
    this.formulario.controls.convenioId.valueChanges.subscribe((id) => this.elegido.set(id));
  }

  ngOnInit(): void {
    const actual = this.convocatoria();
    if (actual) {
      this.formulario.patchValue(actual);
    }
  }

  protected invalido(campo: keyof typeof this.formulario.controls): boolean {
    const control = this.formulario.controls[campo];
    return control.touched && control.invalid;
  }

  protected imagenFallida(evento: Event): void {
    const imagen = evento.target as HTMLImageElement;
    if (!imagen.src.endsWith(IMAGEN_POR_DEFECTO)) {
      imagen.src = IMAGEN_POR_DEFECTO;
    }
  }

  protected guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      enfocarPrimerError();
      this.toast.add({ severity: 'warn', summary: 'Revise los campos marcados.' });
      return;
    }
    this.guardando.set(true);
    const datos = this.formulario.getRawValue() as DatosConvocatoria;
    this.service.guardarConvocatoria(this.convocatoria()?.id ?? null, datos).subscribe({
      next: () => {
        this.toast.add({ severity: 'success', summary: 'Convocatoria guardada.' });
        this.guardada.emit();
      },
      error: (e: HttpErrorResponse) => {
        this.guardando.set(false);
        this.toast.add({ severity: 'error', summary: mensajeError(e) });
      },
    });
  }
}
