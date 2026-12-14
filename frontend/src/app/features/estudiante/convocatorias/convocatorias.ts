import { DatePipe, DecimalPipe, NgTemplateOutlet } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { DrawerModule } from 'primeng/drawer';
import { InputNumberModule } from 'primeng/inputnumber';
import { PaginatorModule } from 'primeng/paginator';
import { SelectModule } from 'primeng/select';
import { forkJoin } from 'rxjs';

import { AlertasService, ICONOS_ALERTA } from '../../../core/alertas/alertas.service';
import { crearCarga } from '../../../core/api/carga';
import { Estado } from '../../../shared/components/estado/estado';
import { EtiquetaAlcance } from '../../../shared/components/etiquetas/etiquetas';
import { TarjetaConvocatoria } from '../../../shared/components/tarjeta-convocatoria/tarjeta-convocatoria';
import { Catalogos, Convocatoria, ESTADOS, MODALIDADES, NIVELES } from '../../../shared/models/convocatoria.model';
import { ConvocatoriaService } from './convocatoria.service';
import { filtrar, Filtros, NombreFiltro } from './filtros';

const POR_PAGINA = 9;
const MAXIMO_COMPARAR = 3;

const opciones = (mapa: Record<string, string>) => Object.entries(mapa).map(([value, label]) => ({ value, label }));
const lista = (valores: string[]) => valores.map((v) => ({ value: v, label: v }));

@Component({
  selector: 'app-convocatorias',
  imports: [DatePipe, DecimalPipe, NgTemplateOutlet, FormsModule, RouterLink, ButtonModule, DialogModule, DrawerModule,
    InputNumberModule, PaginatorModule, SelectModule, Estado, EtiquetaAlcance, TarjetaConvocatoria],
  templateUrl: './convocatorias.html',
})
export class Convocatorias implements OnInit {
  private readonly service = inject(ConvocatoriaService);
  private readonly router = inject(Router);
  private readonly ruta = inject(ActivatedRoute);
  private readonly toast = inject(MessageService);
  protected readonly alertas = inject(AlertasService);
  protected readonly iconos = ICONOS_ALERTA;
  protected readonly porPagina = POR_PAGINA;
  protected readonly maximo = MAXIMO_COMPARAR;

  protected readonly carga = crearCarga<{ convocatorias: Convocatoria[]; catalogos: Catalogos }>(
    () => forkJoin({ convocatorias: this.service.listar(), catalogos: this.service.catalogos() }),
    { convocatorias: [], catalogos: { carreras: [], periodos: [], paises: [], beneficios: [] } },
  );

  // La URL es la única fuente de los filtros: el filtro rápido y la barra lateral quedan sincronizados.
  private readonly parametros = toSignal(this.ruta.queryParams, { initialValue: {} as Record<string, string> });
  protected readonly filtros = computed(() => this.parametros() as Filtros);
  protected readonly hayFiltros = computed(() => Object.keys(this.filtros()).length > 0);
  protected readonly resultados = computed(() => filtrar(this.carga.datos().convocatorias, this.filtros()));
  private readonly paginaPedida = signal(0);
  protected readonly primero = computed(() => (this.paginaPedida() < this.resultados().length ? this.paginaPedida() : 0));
  protected readonly pagina = computed(() => this.resultados().slice(this.primero(), this.primero() + POR_PAGINA));

  protected readonly selectores = computed(() => {
    const c = this.carga.datos().catalogos;
    const selectores: { nombre: NombreFiltro; etiqueta: string; opciones: { value: string; label: string }[] }[] = [
      { nombre: 'alcance', etiqueta: 'Alcance', opciones: [{ value: 'NACIONAL', label: 'Nacional' }, { value: 'INTERNACIONAL', label: 'Internacional' }] },
      { nombre: 'estado', etiqueta: 'Estado', opciones: opciones(ESTADOS) },
      { nombre: 'nivel', etiqueta: 'Nivel', opciones: NIVELES },
      { nombre: 'modalidad', etiqueta: 'Modalidad', opciones: opciones(MODALIDADES) },
      { nombre: 'doble', etiqueta: 'Doble titulación', opciones: [{ value: 'si', label: 'Con doble titulación' }, { value: 'no', label: 'Sin doble titulación' }] },
      { nombre: 'carrera', etiqueta: 'Carrera', opciones: lista(c.carreras) },
      { nombre: 'pais', etiqueta: 'País', opciones: lista(c.paises) },
      { nombre: 'periodo', etiqueta: 'Periodo', opciones: lista(c.periodos) },
      { nombre: 'beneficio', etiqueta: 'Beneficio', opciones: lista(c.beneficios) },
    ];
    return selectores;
  });
  protected readonly rapidos = [
    { valor: undefined, texto: 'Todos', icono: 'pi-th-large' },
    { valor: 'NACIONAL', texto: 'Nacionales', icono: 'pi-map-marker' },
    { valor: 'INTERNACIONAL', texto: 'Internacionales', icono: 'pi-send' },
  ];

  protected readonly panelFiltros = signal(false);
  private readonly seleccion = signal<number[]>([]);
  protected readonly seleccionadas = computed(() =>
    this.carga.datos().convocatorias.filter((c) => this.seleccion().includes(c.id)),
  );
  protected readonly comparando = signal(false);

  ngOnInit(): void {
    this.carga.cargar();
  }

  protected filtrarPor(nombre: NombreFiltro, valor: string | number | null | undefined): void {
    this.paginaPedida.set(0);
    void this.router.navigate([], {
      queryParams: { [nombre]: valor === '' || valor === undefined ? null : valor },
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }

  protected limpiar(): void {
    this.paginaPedida.set(0);
    void this.router.navigate([], { queryParams: {}, replaceUrl: true });
  }

  protected irA(primero: number): void {
    this.paginaPedida.set(primero);
  }

  protected estaSeleccionada(id: number): boolean {
    return this.seleccion().includes(id);
  }

  protected avisarLimite(): void {
    this.toast.add({ severity: 'warn', summary: `Solo puede comparar hasta ${MAXIMO_COMPARAR} convocatorias.` });
  }

  protected seleccionar(id: number, marcar: boolean): void {
    this.seleccion.update((ids) => (marcar ? [...ids, id] : ids.filter((x) => x !== id)));
  }

  protected quitarSeleccion(): void {
    this.seleccion.set([]);
    this.comparando.set(false);
  }
}
