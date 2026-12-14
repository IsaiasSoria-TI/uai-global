package pe.edu.uai.global.convocatoria.dto;

import java.time.LocalDate;
import java.util.List;

import pe.edu.uai.global.common.catalogo.Nivel;
import pe.edu.uai.global.convocatoria.Alcance;
import pe.edu.uai.global.convocatoria.EstadoVisible;
import pe.edu.uai.global.convocatoria.Modalidad;
import pe.edu.uai.global.costo.dto.DesgloseCostos;

public record ConvocatoriaResponse(
        Long id,
        String titulo,
        String descripcion,
        String periodo,
        String universidad,
        String ciudad,
        String pais,
        String imagenUrl,
        String clima,
        Alcance alcance,
        EstadoVisible estado,
        String categoriaBeneficio,
        String descripcionBeneficio,
        String condicionesViaje,
        int vacantes,
        LocalDate fechaInicioPostulacion,
        LocalDate fechaCierrePostulacion,
        List<String> carreras,
        Nivel nivel,
        Modalidad modalidad,
        boolean dobleTitulacion,
        int cicloMinimo,
        String idiomaRequerido,
        String requisitosAcademicos,
        String rutaConvalidacion,
        DesgloseCostos costos) {
}
