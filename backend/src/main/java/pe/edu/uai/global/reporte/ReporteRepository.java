package pe.edu.uai.global.reporte;

import org.springframework.data.repository.Repository;

import pe.edu.uai.global.postulacion.Postulacion;

/** Solo consultas agregadas; el módulo de reportes no tiene tabla propia. */
public interface ReporteRepository extends Repository<Postulacion, Long> {
}
