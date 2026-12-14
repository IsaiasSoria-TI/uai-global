package pe.edu.uai.global.convenio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ConvenioResponse(Long id, String codigo, LocalDate fechaInicio, LocalDate fechaFin, boolean activo,
        String categoriaBeneficio, String descripcionBeneficio, String condicionesViaje, String universidad,
        String pais, String ciudad, String sitioWeb, String imagenUrl, String clima, BigDecimal costoPasaje,
        BigDecimal costoVisa, BigDecimal costoSeguro, BigDecimal alojamiento, BigDecimal alimentacion,
        BigDecimal transporte) {
}
