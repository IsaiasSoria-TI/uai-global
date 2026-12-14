package pe.edu.uai.global.convocatoria.dto;

import java.time.LocalDate;
import java.util.List;

public record ConvocatoriaResumenResponse(
        Long id,
        String titulo,
        String descripcion,
        String periodo,
        String universidad,
        String pais,
        int vacantes,
        LocalDate fechaInicioPostulacion,
        LocalDate fechaCierrePostulacion,
        List<String> carreras) {
}
