import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputNumberModule } from 'primeng/inputnumber';
import { InputTextModule } from 'primeng/inputtext';
import { PaginatorModule } from 'primeng/paginator';
import { TextareaModule } from 'primeng/textarea';
import { ToggleSwitchModule } from 'primeng/toggleswitch';
import { of, switchMap, tap } from 'rxjs';

import { crearCarga } from '../../../core/api/carga';
import { mensajeError } from '../../../core/api/errores';
import { Estado } from '../../../shared/components/estado/estado';
import { ConvenioAdmin, DatosConvenio } from '../../../shared/models/admin.model';
import { IMAGEN_POR_DEFECTO } from '../../../shared/models/convocatoria.model';
import { enfocarPrimerError } from '../../../shared/utils/formulario';
import { reducirImagen } from '../../../shared/utils/imagen';
import { sinAcentos } from '../../../shared/utils/texto';
import { AdminService } from '../admin.service';

const POR_PAGINA = 8;
const ENLACE = /^https?:\/\/\S+$/;
/** Prefijo de las imágenes subidas desde esta pantalla. */
const SUBIDA = '/api/imagenes/';
const IMAGEN = /^(https?:\/\/\S+|img\/[\w./-]+|\/api\/imagenes\/\S+)$/;

@Component({
  selector: 'app-convenios',
  imports: [
    DatePipe,
    DecimalPipe,
    FormsModule,
    ReactiveFormsModule,
    ButtonModule,
    DialogModule,
    InputNumberModule,
    InputTextModule,
    PaginatorModule,
    TextareaModule,
    ToggleSwitchModule,
    Estado,
  ],
  templateUrl: './convenios.html',
})
export class Convenios implements OnInit {
  private readonly service = inject(AdminService);
  private readonly toast = inject(MessageService);
  private readonly fb = inject(FormBuilder);

  protected readonly porPagina = POR_PAGINA;
  protected readonly costos = [
    { campo: 'costoPasaje', texto: 'Pasaje (único)' },
    { campo: 'costoVisa', texto: 'Visa (único)' },
    { campo: 'costoSeguro', texto: 'Seguro (único)' },
    { campo: 'alojamiento', texto: 'Alojamiento al mes' },
    { campo: 'alimentacion', texto: 'Alimentación al mes' },
    { campo: 'transporte', texto: 'Transporte al mes' },
  ];
  protected readonly carga = crearCarga<ConvenioAdmin[]>(() => this.service.convenios(), []);

  protected readonly texto = signal('');
  private readonly paginaPedida = signal(0);
  protected readonly resultados = computed(() => {
    const buscado = sinAcentos(this.texto().trim());
    return this.carga
      .datos()
      .filter(
        (c) =>
          !buscado ||
          sinAcentos(`${c.codigo} ${c.universidad} ${c.pais} ${c.ciudad}`).includes(buscado),
      );
  });
  protected readonly primero = computed(() =>
    this.paginaPedida() < this.resultados().length ? this.paginaPedida() : 0,
  );
  protected readonly pagina = computed(() =>
    this.resultados().slice(this.primero(), this.primero() + POR_PAGINA),
  );

  /** null: cerrado; id null: convenio nuevo. */
  protected readonly editando = signal<{ id: number | null } | null>(null);
  protected readonly guardando = signal(false);
  protected readonly vistaPrevia = signal('');
  /** Foto elegida que aún no se envía; se sube al guardar, cuando el convenio ya existe. */
  private readonly imagenNueva = signal<Blob | null>(null);
  protected readonly imagenSubida = computed(
    () => !!this.imagenNueva() || this.vistaPrevia().startsWith(SUBIDA),
  );

  private readonly monto = () =>
    this.fb.control<number | null>(0, [Validators.required, Validators.min(0)]);
  private readonly requerido = (maximo: number) =>
    this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(maximo)]);

  protected readonly formulario = this.fb.group({
    codigo: this.requerido(30),
    fechaInicio: this.requerido(10),
    fechaFin: this.requerido(10),
    activo: this.fb.nonNullable.control(true),
    categoriaBeneficio: this.requerido(60),
    descripcionBeneficio: this.fb.control<string | null>(null),
    condicionesViaje: this.fb.control<string | null>(null),
    universidad: this.requerido(150),
    pais: this.requerido(80),
    ciudad: this.requerido(80),
    sitioWeb: this.fb.control<string | null>(null, Validators.pattern(ENLACE)),
    imagenUrl: this.fb.control<string | null>(null, Validators.pattern(IMAGEN)),
    clima: this.fb.control<string | null>(null),
    costoPasaje: this.monto(),
    costoVisa: this.monto(),
    costoSeguro: this.monto(),
    alojamiento: this.monto(),
    alimentacion: this.monto(),
    transporte: this.monto(),
  });

  constructor() {
    this.formulario.controls.imagenUrl.valueChanges.subscribe((url) =>
      this.vistaPrevia.set(url?.trim() ?? ''),
    );
  }

  ngOnInit(): void {
    this.carga.cargar();
  }

  protected irA(primero: number): void {
    this.paginaPedida.set(primero);
  }

  protected abrir(convenio: ConvenioAdmin | null): void {
    this.formulario.reset();
    if (convenio) {
      this.formulario.patchValue(convenio);
    }
    this.vistaPrevia.set(convenio?.imagenUrl ?? '');
    this.imagenNueva.set(null);
    this.guardando.set(false);
    this.editando.set({ id: convenio?.id ?? null });
  }

  protected invalido(campo: string): boolean {
    const control = this.formulario.get(campo)!;
    return control.touched && control.invalid;
  }

  protected imagenFallida(evento: Event): void {
    const imagen = evento.target as HTMLImageElement;
    if (!imagen.src.endsWith(IMAGEN_POR_DEFECTO)) {
      imagen.src = IMAGEN_POR_DEFECTO;
    }
  }

  protected async elegirImagen(campo: HTMLInputElement): Promise<void> {
    const archivo = campo.files?.[0];
    campo.value = '';
    if (!archivo) {
      return;
    }
    const dialogo = this.editando();
    try {
      const { jpeg, vista } = await reducirImagen(archivo);
      if (this.editando() !== dialogo) {
        return;
      }
      const enlace = this.formulario.controls.imagenUrl;
      if (enlace.invalid) {
        enlace.setValue(null);
      }
      this.imagenNueva.set(jpeg);
      this.vistaPrevia.set(vista);
    } catch {
      this.toast.add({
        severity: 'error',
        summary: 'No se pudo leer la imagen. Use un archivo JPG, PNG o WebP.',
      });
    }
  }

  protected quitarImagen(): void {
    this.imagenNueva.set(null);
    this.formulario.controls.imagenUrl.setValue(null);
  }

  protected guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      enfocarPrimerError();
      this.toast.add({ severity: 'warn', summary: 'Revise los campos marcados.' });
      return;
    }
    this.guardando.set(true);
    const datos = this.formulario.getRawValue() as DatosConvenio;
    const imagen = this.imagenNueva();
    let guardado = false;
    this.service
      .guardarConvenio(this.editando()!.id, datos)
      .pipe(
        // Si falla la imagen, al reintentar se actualiza este convenio en vez de crear otro.
        tap((convenio) => {
          guardado = true;
          this.editando.set({ id: convenio.id });
        }),
        switchMap((convenio) =>
          imagen ? this.service.subirImagen(convenio.id, imagen) : of(undefined),
        ),
      )
      .subscribe({
        next: () => {
          this.editando.set(null);
          this.toast.add({ severity: 'success', summary: 'Convenio guardado.' });
          this.actualizarLista();
        },
        error: (e: HttpErrorResponse) => {
          this.guardando.set(false);
          this.toast.add({
            severity: 'error',
            summary: guardado
              ? `El convenio se guardó, pero la imagen no: ${mensajeError(e)}`
              : mensajeError(e),
          });
          if (guardado) {
            this.actualizarLista();
          }
        },
      });
  }

  private actualizarLista(): void {
    this.service.convenios().subscribe({
      next: (lista) => this.carga.datos.set(lista),
      error: () => this.carga.cargar(),
    });
  }
}
