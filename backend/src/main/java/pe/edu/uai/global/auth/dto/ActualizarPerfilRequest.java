package pe.edu.uai.global.auth.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import pe.edu.uai.global.common.catalogo.Nivel;

public record ActualizarPerfilRequest(
        @NotNull(message = "Seleccione el nivel") Nivel nivel,
        @NotNull(message = "Indique el ciclo") @Min(value = 1, message = "El ciclo va de 1 a 14")
        @Max(value = 14, message = "El ciclo va de 1 a 14") Integer ciclo) {
}
