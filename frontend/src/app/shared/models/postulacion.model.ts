export type EstadoPostulacion = 'BORRADOR' | 'ENVIADA' | 'EN_REVISION' | 'ACEPTADA' | 'RECHAZADA';

export const ESTADOS_POSTULACION: Record<EstadoPostulacion, string> = {
  BORRADOR: 'Borrador',
  ENVIADA: 'Enviada',
  EN_REVISION: 'En revisión',
  ACEPTADA: 'Aceptada',
  RECHAZADA: 'Rechazada',
};

/** Deben coincidir con PostulacionService.TIPOS. */
export const TIPOS_DOCUMENTO = [
  'Formato de postulación',
  'Certificado de notas',
  'Carta de motivación',
  'DNI o pasaporte',
  'Otro',
];

export const MAXIMO_PDF = 5 * 1024 * 1024;

/** Con «url» es un enlace externo; sin ella, un PDF que se descarga desde la API. */
export interface Formato {
  id: number;
  convocatoriaId: number;
  nombre: string;
  url: string | null;
}

export interface Documento {
  id: number;
  tipo: string;
  nombreArchivo: string;
  tamanoBytes: number;
  subidoEn: string;
}

export interface Postulacion {
  id: number;
  convocatoriaId: number;
  convocatoria: string;
  universidad: string;
  periodo: string;
  estado: EstadoPostulacion;
  observacion: string | null;
  actualizadoEn: string;
  editable: boolean;
  documentos: Documento[];
  formatos: Formato[];
}

export interface PostulacionAdmin {
  id: number;
  convocatoriaId: number;
  convocatoria: string;
  universidad: string;
  estudiante: string;
  email: string;
  carrera: string | null;
  sede: string | null;
  estado: EstadoPostulacion;
  observacion: string | null;
  actualizadoEn: string;
  vacantes: number;
  aceptadas: number;
  documentos: Documento[];
}

export interface Elegibilidad {
  puedePostular: boolean;
  motivo: string | null;
  postulacionId: number | null;
}
