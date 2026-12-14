package pe.edu.uai.global.convocatoria.dto;

import java.time.LocalDate;
import java.util.List;

import pe.edu.uai.global.common.catalogo.Nivel;
import pe.edu.uai.global.convocatoria.Alcance;
import pe.edu.uai.global.convocatoria.EstadoConvocatoria;
import pe.edu.uai.global.convocatoria.EstadoVisible;
import pe.edu.uai.global.convocatoria.Modalidad;

/** Incluye borradores y los valores guardados, para poder editarlos. */
public record ConvocatoriaAdminResponse(Long id, Long convenioId, String titulo, String descripcion, String periodo,
        Integer vacantes, LocalDate fechaInicioPostulacion, LocalDate fechaCierrePostulacion,
        EstadoConvocatoria estado, EstadoVisible estadoVisible, String universidad, String pais, String imagenUrl,
        Alcance alcance, List<Long> carreraIds, Integer duracionMeses, Nivel nivel, Modalidad modalidad,
        boolean dobleTitulacion, Integer cicloMinimo, String idiomaRequerido, String requisitosAcademicos,
        String rutaConvalidacion, long postulaciones) {
}
