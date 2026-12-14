package pe.edu.uai.global.almacen;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class AlmacenConfig {

    @Bean
    AlmacenArchivos almacenArchivos(@Value("${app.supabase.url:}") String url,
            @Value("${app.supabase.clave:}") String clave, @Value("${app.supabase.bucket:documentos}") String bucket,
            @Value("${app.almacen.directorio:../almacen-local}") String directorio,
            @Value("${app.almacen.exigir-supabase:false}") boolean exigirSupabase) {
        if (!url.isBlank() && !clave.isBlank()) {
            return new AlmacenSupabase(RestClient.builder(), url.strip(), clave.strip(),
                    bucket.isBlank() ? "documentos" : bucket.strip());
        }
        if (exigirSupabase) {
            // En un contenedor la carpeta local se borra al apagarse: es preferible no arrancar a perder documentos.
            throw new IllegalStateException("Faltan SUPABASE_URL y SUPABASE_SERVICE_KEY para guardar los documentos");
        }
        log.warn("Supabase Storage sin configurar: los archivos se guardan en la carpeta local (solo desarrollo)");
        return new AlmacenLocal(Path.of(directorio));
    }
}
