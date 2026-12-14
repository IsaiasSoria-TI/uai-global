package pe.edu.uai.global.alerta;

import java.time.LocalDate;

public record AlertaResponse(String clave, Tipo tipo, String mensaje, Long convocatoriaId, LocalDate fecha) {

    public enum Tipo {
        NUEVA,
        CIERRE,
        ESTADO
    }
}
