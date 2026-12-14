import { Alcance, EstadoVisible, Modalidad, Nivel } from './convocatoria.model';

export type EstadoGuardado = 'BORRADOR' | 'PUBLICADA' | 'CERRADA';

export interface DatosConvocatoria {
  convenioId: number;
  titulo: string;
  descripcion: string;
  periodo: string;
  vacantes: number;
  fechaInicioPostulacion: string;
  fechaCierrePostulacion: string;
  carreraIds: number[];
  duracionMeses: number;
  nivel: Nivel;
  modalidad: Modalidad;
  dobleTitulacion: boolean;
  cicloMinimo: number | null;
  idiomaRequerido: string | null;
  requisitosAcademicos: string | null;
  rutaConvalidacion: string | null;
}

export interface ConvocatoriaAdmin extends DatosConvocatoria {
  id: number;
  estado: EstadoGuardado;
  estadoVisible: EstadoVisible;
  universidad: string;
  pais: string;
  imagenUrl: string | null;
  alcance: Alcance;
  postulaciones: number;
}

export interface DatosConvenio {
  codigo: string;
  fechaInicio: string;
  fechaFin: string;
  activo: boolean;
  categoriaBeneficio: string;
  descripcionBeneficio: string | null;
  condicionesViaje: string | null;
  universidad: string;
  pais: string;
  ciudad: string;
  sitioWeb: string | null;
  imagenUrl: string | null;
  clima: string | null;
  costoPasaje: number;
  costoVisa: number;
  costoSeguro: number;
  alojamiento: number;
  alimentacion: number;
  transporte: number;
}

export interface ConvenioAdmin extends DatosConvenio {
  id: number;
}

export interface Carrera {
  id: number;
  nombre: string;
  enUso: boolean;
}

export interface Indicadores {
  convocatorias: number;
  abiertas: number;
  internacionales: number;
  carreras: number;
}

export interface Conteo {
  nombre: string;
  total: number;
}

export interface Reporte {
  porSede: Conteo[];
  porCarrera: Conteo[];
  porPais: Conteo[];
  porEstado: Conteo[];
  estudiantes: number;
  postulantes: number;
  tasa: number;
}
