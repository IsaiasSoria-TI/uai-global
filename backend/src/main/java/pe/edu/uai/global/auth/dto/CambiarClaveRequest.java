package pe.edu.uai.global.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambiarClaveRequest(
        @NotBlank(message = "Ingrese su contraseña actual") @Size(max = 72) String actual,
        @NotBlank(message = "Ingrese la nueva contraseña") @Size(max = 72) String nueva) {
}
