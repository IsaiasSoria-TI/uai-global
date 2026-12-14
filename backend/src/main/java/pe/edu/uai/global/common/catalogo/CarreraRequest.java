package pe.edu.uai.global.common.catalogo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CarreraRequest(
        @NotBlank(message = "Escriba el nombre de la carrera") @Size(max = 120, message = "Hasta 120 caracteres") String nombre) {
}
