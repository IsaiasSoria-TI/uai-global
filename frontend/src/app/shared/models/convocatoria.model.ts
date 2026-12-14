export interface ConvocatoriaResumen {
  id: number;
  titulo: string;
  descripcion: string;
  periodo: string;
  universidad: string;
  pais: string;
  vacantes: number;
  fechaInicioPostulacion: string;
  fechaCierrePostulacion: string;
  carreras: string[];
}
