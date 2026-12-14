package pe.edu.uai.global.postulacion.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.uai.global.postulacion.EstadoPostulacion;

public record CambiarEstadoRequest(
        @NotNull(message = "Seleccione el estado") EstadoPostulacion estado,
        @Size(max = 500, message = "La observación admite hasta 500 caracteres") String observacion) {
}
