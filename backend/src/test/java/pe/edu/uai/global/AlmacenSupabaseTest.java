package pe.edu.uai.global;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import pe.edu.uai.global.almacen.AlmacenArchivos;
import pe.edu.uai.global.almacen.AlmacenConfig;
import pe.edu.uai.global.almacen.AlmacenLocal;
import pe.edu.uai.global.almacen.AlmacenSupabase;

/** Peticiones a Supabase Storage y arranque sin configurarlo. Las claves son ficticias. */
class AlmacenSupabaseTest {

    private static final String RUTA = "https://ref.supabase.co/storage/v1/object/documentos/a/b.pdf";

    private final RestClient.Builder constructor = RestClient.builder();
    private final MockRestServiceServer servidor = MockRestServiceServer.bindTo(constructor).build();

    @Test
    void laClaveNuevaSoloVaEnApikey() {
        servidor.expect(requestTo(RUTA)).andExpect(method(HttpMethod.POST))
                .andExpect(header("apikey", "sb_secret_ficticia"))
                .andExpect(headerDoesNotExist(HttpHeaders.AUTHORIZATION))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andRespond(withSuccess());
        new AlmacenSupabase(constructor, "https://ref.supabase.co/", "sb_secret_ficticia", "documentos")
                .guardar("a/b.pdf", new byte[] { 1 });
        servidor.verify();
    }

    @Test
    void laClaveAntiguaVaTambienEnAuthorization() {
        servidor.expect(requestTo(RUTA)).andExpect(header("apikey", "eyJficticia"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer eyJficticia"))
                .andRespond(withSuccess(new byte[] { 7 }, MediaType.APPLICATION_PDF));
        assertThat(new AlmacenSupabase(constructor, "https://ref.supabase.co", "eyJficticia", "documentos")
                .leer("a/b.pdf")).containsExactly(7);
    }

    @Test
    void enProduccionNoArrancaSinSupabase() {
        var contexto = new ApplicationContextRunner().withUserConfiguration(AlmacenConfig.class);
        contexto.run(c -> assertThat(c.getBean(AlmacenArchivos.class)).isInstanceOf(AlmacenLocal.class));
        contexto.withPropertyValues("app.almacen.exigir-supabase=true")
                .run(c -> assertThat(c).getFailure().rootCause().hasMessageContaining("SUPABASE_URL"));
        contexto.withPropertyValues("app.almacen.exigir-supabase=true", "app.supabase.url=https://ref.supabase.co",
                "app.supabase.clave=sb_secret_ficticia")
                .run(c -> assertThat(c.getBean(AlmacenArchivos.class)).isInstanceOf(AlmacenSupabase.class));
    }
}
