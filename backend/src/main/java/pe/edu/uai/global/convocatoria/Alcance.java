package pe.edu.uai.global.convocatoria;

public enum Alcance {
    NACIONAL,
    INTERNACIONAL;

    public static Alcance de(String pais) {
        return "Perú".equalsIgnoreCase(pais) ? NACIONAL : INTERNACIONAL;
    }
}
