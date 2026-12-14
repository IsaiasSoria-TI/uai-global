package pe.edu.uai.global.almacen;

/** Archivos privados: solo el backend los lee y escribe. */
public interface AlmacenArchivos {

    void guardar(String ruta, byte[] contenido);

    byte[] leer(String ruta);

    void borrar(String ruta);
}
