package pe.edu.uai.global.common.error;

import java.time.Instant;
import java.util.Map;

public record ApiError(Instant fecha, int estado, String mensaje, Map<String, String> errores) {

    static ApiError de(int estado, String mensaje) {
        return new ApiError(Instant.now(), estado, mensaje, Map.of());
    }
}
