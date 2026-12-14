package pe.edu.uai.global.convenio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Un convenio con su universidad y los costos referenciales del destino, en soles. */
public record ConvenioRequest(
        @NotBlank(message = "Escriba el código") @Size(max = 30, message = "Código: hasta 30 caracteres") String codigo,
        @NotNull(message = "Indique la fecha de inicio") LocalDate fechaInicio,
        @NotNull(message = "Indique la fecha de fin") LocalDate fechaFin,
        boolean activo,
        @NotBlank(message = "Indique el tipo de beneficio") @Size(max = 60, message = "Beneficio: hasta 60 caracteres") String categoriaBeneficio,
        @Size(max = 500, message = "Descripción del beneficio: hasta 500 caracteres") String descripcionBeneficio,
        @Size(max = 2000, message = "Condiciones de viaje: hasta 2000 caracteres") String condicionesViaje,
        @NotBlank(message = "Escriba la universidad") @Size(max = 150, message = "Universidad: hasta 150 caracteres") String universidad,
        @NotBlank(message = "Escriba el país") @Size(max = 80, message = "País: hasta 80 caracteres") String pais,
        @NotBlank(message = "Escriba la ciudad") @Size(max = 80, message = "Ciudad: hasta 80 caracteres") String ciudad,
        @Size(max = 200, message = "Sitio web: hasta 200 caracteres") @Pattern(regexp = "^$|https?://\\S+", message = "El sitio web debe empezar con http:// o https://") String sitioWeb,
        @Size(max = 500, message = "Imagen: hasta 500 caracteres") @Pattern(regexp = "^$|https?://\\S+|img/[\\w./-]+|/api/imagenes/universidades/\\d+\\?v=\\d+", message = "La imagen debe ser un enlace http:// o https://") String imagenUrl,
        @Size(max = 120, message = "Clima: hasta 120 caracteres") String clima,
        @NotNull(message = "Indique el costo del pasaje") @DecimalMin(value = "0", message = "Los costos no pueden ser negativos") @DecimalMax(value = "99999999", message = "Monto demasiado alto") BigDecimal costoPasaje,
        @NotNull(message = "Indique el costo de la visa") @DecimalMin(value = "0", message = "Los costos no pueden ser negativos") @DecimalMax(value = "99999999", message = "Monto demasiado alto") BigDecimal costoVisa,
        @NotNull(message = "Indique el costo del seguro") @DecimalMin(value = "0", message = "Los costos no pueden ser negativos") @DecimalMax(value = "99999999", message = "Monto demasiado alto") BigDecimal costoSeguro,
        @NotNull(message = "Indique el alojamiento mensual") @DecimalMin(value = "0", message = "Los costos no pueden ser negativos") @DecimalMax(value = "99999999", message = "Monto demasiado alto") BigDecimal alojamiento,
        @NotNull(message = "Indique la alimentación mensual") @DecimalMin(value = "0", message = "Los costos no pueden ser negativos") @DecimalMax(value = "99999999", message = "Monto demasiado alto") BigDecimal alimentacion,
        @NotNull(message = "Indique el transporte mensual") @DecimalMin(value = "0", message = "Los costos no pueden ser negativos") @DecimalMax(value = "99999999", message = "Monto demasiado alto") BigDecimal transporte) {
}
