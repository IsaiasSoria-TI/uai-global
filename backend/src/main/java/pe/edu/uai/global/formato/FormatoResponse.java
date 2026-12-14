package pe.edu.uai.global.formato;

/** Si es un archivo, «url» va vacío y se descarga desde la API. */
public record FormatoResponse(Long id, Long convocatoriaId, String nombre, String url) {

    public static FormatoResponse de(Formato f) {
        return new FormatoResponse(f.getId(), f.getConvocatoriaId(), f.getNombre(), f.getUrl());
    }
}
