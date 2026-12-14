package pe.edu.uai.global.auth.dto;

import java.time.Instant;

public record LoginResponse(String token, Instant expiraEn, UsuarioResponse usuario) {
}
