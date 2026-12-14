package pe.edu.uai.global.postulacion.dto;

import java.time.Instant;

public record DocumentoResponse(Long id, String tipo, String nombreArchivo, long tamanoBytes, Instant subidoEn) {
}
