package pe.edu.uai.global.common.error;

/** Dato que no cumple una regla de validación (HTTP 400). */
public class DatoInvalidoException extends RuntimeException {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
