package pe.edu.uai.global.auth.dto;

import pe.edu.uai.global.common.catalogo.Nivel;

public record EstudianteResponse(Long id, String nombres, String apellidos, String email, String sede,
        String carrera, Nivel nivel, Integer ciclo, boolean activo) {
}
