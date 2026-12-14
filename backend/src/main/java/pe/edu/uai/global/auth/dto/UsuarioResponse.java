package pe.edu.uai.global.auth.dto;

public record UsuarioResponse(String nombres, String apellidos, String email, String rol, boolean claveTemporal) {
}
