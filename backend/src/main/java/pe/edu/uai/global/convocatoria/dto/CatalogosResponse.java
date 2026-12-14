package pe.edu.uai.global.convocatoria.dto;

import java.util.List;

/** Valores para los filtros del catálogo, sacados de los datos. */
public record CatalogosResponse(List<String> carreras, List<String> periodos, List<String> paises,
        List<String> beneficios) {
}
