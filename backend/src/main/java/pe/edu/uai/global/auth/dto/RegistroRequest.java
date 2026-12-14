package pe.edu.uai.global.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pe.edu.uai.global.common.catalogo.Nivel;

/** El rol no forma parte de la petición: lo asigna el backend. */
public record RegistroRequest(
        @NotBlank(message = "Los nombres son obligatorios") @Size(max = 100, message = "Nombres demasiado largos")
        String nombres,
        @NotBlank(message = "Los apellidos son obligatorios") @Size(max = 100, message = "Apellidos demasiado largos")
        String apellidos,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no es válido")
        @Size(max = 150, message = "El correo es demasiado largo")
        String email,
        @NotBlank(message = "La contraseña es obligatoria") @Size(max = 72, message = "La contraseña es demasiado larga")
        String password,
        @NotBlank(message = "Confirme la contraseña") @Size(max = 72, message = "La contraseña es demasiado larga")
        String confirmacion,
        @NotNull(message = "Seleccione la sede") Long sedeId,
        @NotNull(message = "Seleccione la carrera") Long carreraId,
        @NotNull(message = "Seleccione el nivel") Nivel nivel,
        @NotNull(message = "Indique el ciclo") @Min(value = 1, message = "El ciclo va de 1 a 14")
        @Max(value = 14, message = "El ciclo va de 1 a 14")
        Integer ciclo) {
}
