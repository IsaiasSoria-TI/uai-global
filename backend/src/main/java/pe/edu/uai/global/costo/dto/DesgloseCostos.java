package pe.edu.uai.global.costo.dto;

import java.math.BigDecimal;

/** Montos en soles. Alojamiento, alimentación y transporte son mensuales. */
public record DesgloseCostos(BigDecimal pasaje, BigDecimal visa, BigDecimal seguro, BigDecimal alojamiento,
        BigDecimal alimentacion, BigDecimal transporte, int meses, BigDecimal total) {

    /** Único cálculo del presupuesto: pasaje + visa + seguro + (suma mensual × meses). */
    public static DesgloseCostos calcular(BigDecimal pasaje, BigDecimal visa, BigDecimal seguro,
            BigDecimal alojamiento, BigDecimal alimentacion, BigDecimal transporte, int meses) {
        BigDecimal mensual = alojamiento.add(alimentacion).add(transporte);
        BigDecimal total = pasaje.add(visa).add(seguro).add(mensual.multiply(BigDecimal.valueOf(meses)));
        return new DesgloseCostos(pasaje, visa, seguro, alojamiento, alimentacion, transporte, meses, total);
    }
}
