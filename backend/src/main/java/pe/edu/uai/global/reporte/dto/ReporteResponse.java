package pe.edu.uai.global.reporte.dto;

import java.util.List;

/** «tasa» es el porcentaje de estudiantes activos con al menos una postulación enviada. */
public record ReporteResponse(List<Conteo> porSede, List<Conteo> porCarrera, List<Conteo> porPais,
        List<Conteo> porEstado, long estudiantes, long postulantes, double tasa) {
}
