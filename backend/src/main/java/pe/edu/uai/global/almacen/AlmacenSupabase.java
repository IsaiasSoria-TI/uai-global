package pe.edu.uai.global.almacen;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/**
 * Bucket privado de Supabase Storage. La clave de servicio nunca sale del backend.
 * Las claves nuevas (sb_secret_…) van solo en `apikey`; la antigua `service_role` es un JWT y va también en
 * `Authorization`.
 */
public class AlmacenSupabase implements AlmacenArchivos {

    private final RestClient cliente;
    private final String bucket;

    public AlmacenSupabase(RestClient.Builder constructor, String url, String clave, String bucket) {
        constructor.baseUrl(url.replaceAll("/+$", "") + "/storage/v1/object").defaultHeader("apikey", clave);
        if (clave.startsWith("eyJ")) {
            constructor.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + clave);
        }
        this.cliente = constructor.build();
        this.bucket = bucket;
    }

    @Override
    public void guardar(String ruta, byte[] contenido) {
        cliente.post().uri("/" + bucket + "/" + ruta).contentType(MediaType.APPLICATION_PDF).body(contenido)
                .retrieve().toBodilessEntity();
    }

    @Override
    public byte[] leer(String ruta) {
        return cliente.get().uri("/" + bucket + "/" + ruta).retrieve().body(byte[].class);
    }

    @Override
    public void borrar(String ruta) {
        cliente.delete().uri("/" + bucket + "/" + ruta).retrieve().toBodilessEntity();
    }
}
