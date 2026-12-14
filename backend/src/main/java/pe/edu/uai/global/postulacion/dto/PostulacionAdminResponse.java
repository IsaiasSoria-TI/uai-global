package pe.edu.uai.global.postulacion.dto;

import java.time.Instant;
import java.util.List;

import pe.edu.uai.global.postulacion.EstadoPostulacion;

public record PostulacionAdminResponse(Long id, Long convocatoriaId, String convocatoria, String universidad,
        String estudiante, String email, String carrera, String sede, EstadoPostulacion estado,
        String observacion, Instant actualizadoEn, int vacantes, long aceptadas,
        List<DocumentoResponse> documentos) {
}
