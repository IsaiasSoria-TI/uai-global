package pe.edu.uai.global.postulacion.dto;

/** «motivo» explica por qué no se puede postular. */
public record ElegibilidadResponse(boolean puedePostular, String motivo, Long postulacionId) {
}
