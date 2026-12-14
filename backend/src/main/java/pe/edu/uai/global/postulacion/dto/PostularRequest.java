package pe.edu.uai.global.postulacion.dto;

import jakarta.validation.constraints.NotNull;

public record PostularRequest(@NotNull(message = "Indique la convocatoria") Long convocatoriaId) {
}
