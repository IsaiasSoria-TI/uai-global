export type Nivel = 'PREGRADO' | 'POSGRADO';

export type Alcance = 'NACIONAL' | 'INTERNACIONAL';
export type EstadoVisible = 'ABIERTA' | 'PROXIMA' | 'CERRADA';
export type Modalidad = 'PRESENCIAL' | 'COIL';

/** Montos en soles; alojamiento, alimentación y transporte son mensuales. */
export interface Costos {
  pasaje: number;
  visa: number;
  seguro: number;
  alojamiento: number;
  alimentacion: number;
  transporte: number;
  meses: number;
  total: number;
}

export interface Convocatoria {
  id: number;
  titulo: string;
  descripcion: string;
  periodo: string;
  universidad: string;
  ciudad: string;
  pais: string;
  imagenUrl: string | null;
  clima: string | null;
  alcance: Alcance;
  estado: EstadoVisible;
  categoriaBeneficio: string;
  descripcionBeneficio: string | null;
  condicionesViaje: string | null;
  vacantes: number;
  fechaInicioPostulacion: string;
  fechaCierrePostulacion: string;
  carreras: string[];
  nivel: Nivel;
  modalidad: Modalidad;
  dobleTitulacion: boolean;
  cicloMinimo: number;
  idiomaRequerido: string | null;
  requisitosAcademicos: string | null;
  rutaConvalidacion: string | null;
  costos: Costos;
}

export interface Catalogos {
  carreras: string[];
  periodos: string[];
  paises: string[];
  beneficios: string[];
}

export const ALCANCES: Record<Alcance, string> = { NACIONAL: 'Nacional', INTERNACIONAL: 'Internacional' };
export const ESTADOS: Record<EstadoVisible, string> = { ABIERTA: 'Abierta', PROXIMA: 'Próxima', CERRADA: 'Cerrada' };
export const MODALIDADES: Record<Modalidad, string> = { PRESENCIAL: 'Presencial', COIL: 'COIL (en línea)' };

export const NIVELES: { label: string; value: Nivel }[] = [
  { label: 'Pregrado', value: 'PREGRADO' },
  { label: 'Posgrado', value: 'POSGRADO' },
];

export const IMAGEN_POR_DEFECTO = 'img/campus.svg';
