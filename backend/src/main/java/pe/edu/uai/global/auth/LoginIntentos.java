package pe.edu.uai.global.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.common.error.DemasiadosIntentosException;

/**
 * Bloqueo temporal por correo tras varios intentos fallidos. Se cuenta igual exista o no la cuenta,
 * para no revelar qué correos están registrados. Vive en memoria: sirve para una sola instancia.
 */
@Component
@RequiredArgsConstructor
public class LoginIntentos {

    private static final int MAXIMO = 5;
    private static final Duration BLOQUEO = Duration.ofMinutes(15);
    private static final int LIMITE_ENTRADAS = 10_000;

    private final Clock clock;
    private final Map<String, Estado> estados = new ConcurrentHashMap<>();

    public void comprobar(String email) {
        Estado estado = estados.get(email);
        if (estado != null && estado.fallos() >= MAXIMO && !caducado(estado)) {
            throw new DemasiadosIntentosException("Demasiados intentos fallidos. Espere 15 minutos.");
        }
    }

    public void registrarFallo(String email) {
        if (estados.size() >= LIMITE_ENTRADAS) {
            estados.values().removeIf(this::caducado);
        }
        estados.compute(email, (k, v) -> new Estado(
                v == null || caducado(v) ? 1 : v.fallos() + 1, clock.instant()));
    }

    public void limpiar(String email) {
        estados.remove(email);
    }

    private boolean caducado(Estado estado) {
        return estado.ultimo().plus(BLOQUEO).isBefore(clock.instant());
    }

    private record Estado(int fallos, Instant ultimo) {
    }
}
