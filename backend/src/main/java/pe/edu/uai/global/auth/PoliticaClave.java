package pe.edu.uai.global.auth;

import java.nio.charset.StandardCharsets;

import pe.edu.uai.global.common.error.DatoInvalidoException;

/** Mínimo 8 caracteres con letras y números; BCrypt solo admite 72 bytes. */
final class PoliticaClave {

    private PoliticaClave() {
    }

    static void validar(String clave) {
        if (clave.length() < 8 || clave.chars().noneMatch(Character::isLetter)
                || clave.chars().noneMatch(Character::isDigit)) {
            throw new DatoInvalidoException("La contraseña debe tener al menos 8 caracteres, con letras y números");
        }
        if (excede(clave)) {
            throw new DatoInvalidoException("La contraseña es demasiado larga");
        }
    }

    static boolean excede(String clave) {
        return clave.getBytes(StandardCharsets.UTF_8).length > 72;
    }
}
