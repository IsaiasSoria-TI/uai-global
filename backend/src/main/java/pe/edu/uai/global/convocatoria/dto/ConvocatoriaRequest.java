package pe.edu.uai.global.convocatoria.dto;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.uai.global.common.catalogo.Nivel;
import pe.edu.uai.global.convocatoria.Modalidad;

public record ConvocatoriaRequest(
        @NotNull(message = "Seleccione el convenio") Long convenioId,
        @NotBlank(message = "Escriba el título") @Size(max = 150, message = "Título: hasta 150 caracteres") String titulo,
        @NotBlank(message = "Escriba la descripción") @Size(max = 1000, message = "Descripción: hasta 1000 caracteres") String descripcion,
        @NotBlank(message = "Indique el periodo") @Size(max = 20, message = "Periodo: hasta 20 caracteres") String periodo,
        @NotNull(message = "Indique las vacantes") @Min(value = 1, message = "Debe haber al menos 1 vacante") @Max(value = 1000, message = "Vacantes: hasta 1000") Integer vacantes,
        @NotNull(message = "Indique la fecha de apertura") LocalDate fechaInicioPostulacion,
        @NotNull(message = "Indique la fecha de cierre") LocalDate fechaCierrePostulacion,
        @NotNull(message = "Seleccione las carreras") Set<Long> carreraIds,
        @NotNull(message = "Indique la duración") @Min(value = 1, message = "Duración: de 1 a 24 meses") @Max(value = 24, message = "Duración: de 1 a 24 meses") Integer duracionMeses,
        @NotNull(message = "Seleccione el nivel") Nivel nivel,
        @NotNull(message = "Seleccione la modalidad") Modalidad modalidad,
        boolean dobleTitulacion,
        @Min(value = 1, message = "Ciclo mínimo: de 1 a 14") @Max(value = 14, message = "Ciclo mínimo: de 1 a 14") Integer cicloMinimo,
        @Size(max = 120, message = "Idioma: hasta 120 caracteres") String idiomaRequerido,
        @Size(max = 2000, message = "Requisitos: hasta 2000 caracteres") String requisitosAcademicos,
        @Size(max = 2000, message = "Convalidación: hasta 2000 caracteres") String rutaConvalidacion) {
}
