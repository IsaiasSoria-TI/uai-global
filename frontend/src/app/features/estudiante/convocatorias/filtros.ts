import { Convocatoria } from '../../../shared/models/convocatoria.model';

export type NombreFiltro =
  | 'alcance' | 'estado' | 'nivel' | 'modalidad' | 'doble' | 'carrera' | 'pais' | 'periodo' | 'beneficio' | 'presupuesto';

export type Filtros = Partial<Record<NombreFiltro, string>>;

const CAMPOS: Record<Exclude<NombreFiltro, 'presupuesto'>, (c: Convocatoria) => string[]> = {
  alcance: (c) => [c.alcance],
  estado: (c) => [c.estado],
  nivel: (c) => [c.nivel],
  modalidad: (c) => [c.modalidad],
  doble: (c) => [c.dobleTitulacion ? 'si' : 'no'],
  carrera: (c) => c.carreras,
  pais: (c) => [c.pais],
  periodo: (c) => [c.periodo],
  beneficio: (c) => [c.categoriaBeneficio],
};

export function filtrar(convocatorias: Convocatoria[], filtros: Filtros): Convocatoria[] {
  const presupuesto = Number(filtros.presupuesto);
  return convocatorias.filter(
    (c) =>
      (!(presupuesto > 0) || c.costos.total <= presupuesto) &&
      Object.entries(CAMPOS).every(([nombre, valores]) => {
        const buscado = filtros[nombre as NombreFiltro];
        return !buscado || valores(c).includes(buscado);
      }),
  );
}
