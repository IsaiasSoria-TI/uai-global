package pe.edu.uai.global.almacen;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import org.springframework.web.multipart.MultipartFile;

import pe.edu.uai.global.common.error.DatoInvalidoException;

/** PDF validado por su contenido, no por la extensión ni por el tipo que declare el navegador. */
public record ArchivoPdf(String nombre, byte[] contenido) {

    /** Vercel no admite peticiones ni respuestas de más de 4,5 MB. */
    public static final int MAXIMO_BYTES = 4 * 1024 * 1024;

    public static ArchivoPdf de(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new DatoInvalidoException("Adjunte un archivo PDF");
        }
        if (archivo.getSize() > MAXIMO_BYTES) {
            throw new DatoInvalidoException("El archivo supera los 4 MB");
        }
        try {
            byte[] bytes = archivo.getBytes();
            int cola = Math.max(0, bytes.length - 1024);
            String inicio = new String(bytes, 0, Math.min(5, bytes.length), StandardCharsets.ISO_8859_1);
            String fin = new String(bytes, cola, bytes.length - cola, StandardCharsets.ISO_8859_1);
            if (!inicio.equals("%PDF-") || !fin.contains("%%EOF")) {
                throw new DatoInvalidoException("El archivo no es un PDF válido");
            }
            return new ArchivoPdf(limpiar(archivo.getOriginalFilename()), bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** El nombre solo se usa para mostrar y descargar; nunca forma parte de la ruta. */
    private static String limpiar(String original) {
        String nombre = original == null ? "" : original.substring(
                Math.max(original.lastIndexOf('/'), original.lastIndexOf('\\')) + 1);
        nombre = nombre.replaceAll("(?i)\\.pdf$", "").replaceAll("[^\\p{L}\\p{N} ._-]", "_").strip();
        if (nombre.length() > 150) {
            nombre = nombre.substring(0, 150);
        }
        return (nombre.isBlank() ? "documento" : nombre) + ".pdf";
    }
}
