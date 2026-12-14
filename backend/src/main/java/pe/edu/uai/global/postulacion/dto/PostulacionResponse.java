package pe.edu.uai.global.postulacion.dto;

import java.time.Instant;
import java.util.List;

import pe.edu.uai.global.formato.FormatoResponse;
import pe.edu.uai.global.postulacion.EstadoPostulacion;

public record PostulacionResponse(Long id, Long convocatoriaId, String convocatoria, String universidad,
        String periodo, EstadoPostulacion estado, String observacion, Instant actualizadoEn, boolean editable,
        List<DocumentoResponse> documentos, List<FormatoResponse> formatos) {
}
