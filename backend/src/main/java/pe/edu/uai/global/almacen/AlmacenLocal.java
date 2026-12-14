package pe.edu.uai.global.almacen;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Solo para desarrollo: carpeta local ignorada por Git. */
public class AlmacenLocal implements AlmacenArchivos {

    private final Path base;

    public AlmacenLocal(Path base) {
        this.base = base.toAbsolutePath().normalize();
    }

    @Override
    public void guardar(String ruta, byte[] contenido) {
        try {
            Path destino = resolver(ruta);
            Files.createDirectories(destino.getParent());
            Files.write(destino, contenido);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public byte[] leer(String ruta) {
        try {
            return Files.readAllBytes(resolver(ruta));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void borrar(String ruta) {
        try {
            Files.deleteIfExists(resolver(ruta));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path resolver(String ruta) {
        Path destino = base.resolve(ruta).normalize();
        if (!destino.startsWith(base)) {
            throw new IllegalArgumentException("Ruta fuera del almacén");
        }
        return destino;
    }
}
