package pe.edu.uai.global.auth.dto;

import pe.edu.uai.global.common.catalogo.Nivel;

public record PerfilResponse(String nombres, String apellidos, String email, String rol, String sede,
        String carrera, Nivel nivel, Integer ciclo, boolean claveTemporal) {
}
