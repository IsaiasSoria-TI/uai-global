package pe.edu.uai.global;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import pe.edu.uai.global.auth.AuthController;
import pe.edu.uai.global.auth.AuthService;
import pe.edu.uai.global.auth.Rol;
import pe.edu.uai.global.auth.RolNombre;
import pe.edu.uai.global.auth.Usuario;
import pe.edu.uai.global.auth.UsuarioRepository;
import pe.edu.uai.global.config.AppConfig;
import pe.edu.uai.global.config.JwtProperties;
import pe.edu.uai.global.convenio.Convenio;
import pe.edu.uai.global.convenio.ConvenioController;
import pe.edu.uai.global.convenio.ConvenioService;
import pe.edu.uai.global.convenio.ImagenController;
import pe.edu.uai.global.convenio.Universidad;
import pe.edu.uai.global.convocatoria.Convocatoria;
import pe.edu.uai.global.convocatoria.ConvocatoriaController;
import pe.edu.uai.global.convocatoria.ConvocatoriaRepository;
import pe.edu.uai.global.convocatoria.ConvocatoriaService;
import pe.edu.uai.global.convocatoria.EstadoConvocatoria;
import pe.edu.uai.global.security.JwtService;
import pe.edu.uai.global.security.SecurityConfig;
import pe.edu.uai.global.security.UsuarioDetailsService;

/** Login, listado y permisos, con los repositorios simulados (no necesita base de datos). */
@WebMvcTest(controllers = { AuthController.class, ConvocatoriaController.class, ConvenioController.class,
        ImagenController.class },
        properties = "app.jwt.secret=clave-solo-para-pruebas-automaticas-0123456789")
@Import({ SecurityConfig.class, AppConfig.class, JwtService.class, UsuarioDetailsService.class,
        AuthService.class, ConvocatoriaService.class, pe.edu.uai.global.costo.CostoService.class,
        pe.edu.uai.global.auth.LoginIntentos.class })
@EnableConfigurationProperties(JwtProperties.class)
class LoginYConvocatoriasTest {

    private static final String EMAIL = "estudiante@uai.test";
    private static final String CLAVE = "clave-de-prueba";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UsuarioRepository usuarios;

    @MockitoBean
    private ConvocatoriaRepository convocatorias;

    @MockitoBean
    private pe.edu.uai.global.common.catalogo.CarreraRepository carreras;

    @MockitoBean
    private pe.edu.uai.global.costo.CostoDestinoRepository costosDestino;

    @MockitoBean
    private ConvenioService convenios;

    @BeforeEach
    void usuarioDePrueba() {
        Rol rol = mock(Rol.class);
        when(rol.getNombre()).thenReturn(RolNombre.ESTUDIANTE);

        Usuario usuario = mock(Usuario.class);
        when(usuario.getEmail()).thenReturn(EMAIL);
        when(usuario.getNombres()).thenReturn("Estudiante");
        when(usuario.getApellidos()).thenReturn("De Prueba");
        when(usuario.getPasswordHash()).thenReturn(passwordEncoder.encode(CLAVE));
        when(usuario.getRol()).thenReturn(rol);
        when(usuario.isActivo()).thenReturn(true);

        when(usuarios.buscarPorEmail(EMAIL)).thenReturn(Optional.of(usuario));
    }

    @Test
    void loginCorrectoPermiteListarConvocatorias() throws Exception {
        Universidad universidad = mock(Universidad.class);
        when(universidad.getNombre()).thenReturn("Universidad Demo");
        Convenio convenio = mock(Convenio.class);
        when(convenio.getUniversidad()).thenReturn(universidad);
        Convocatoria convocatoria = mock(Convocatoria.class);
        when(convocatoria.getConvenio()).thenReturn(convenio);
        when(convocatoria.getTitulo()).thenReturn("Intercambio");
        when(convocatoria.getVacantes()).thenReturn(2);
        when(convocatoria.getFechaCierrePostulacion()).thenReturn(LocalDate.now().plusDays(10));
        when(convocatoria.getCarreras()).thenReturn(Set.of());
        when(convocatoria.getEstado()).thenReturn(EstadoConvocatoria.PUBLICADA);
        when(convocatoria.estadoVisible(any())).thenReturn(pe.edu.uai.global.convocatoria.EstadoVisible.ABIERTA);
        when(convocatoria.getDuracionMeses()).thenReturn(5);
        when(universidad.getCostoPasaje()).thenReturn(java.math.BigDecimal.TEN);
        when(universidad.getCostoVisa()).thenReturn(java.math.BigDecimal.ZERO);
        when(universidad.getCostoSeguro()).thenReturn(java.math.BigDecimal.ZERO);
        when(convocatorias.findByEstadoIn(any())).thenReturn(List.of(convocatoria));

        mvc.perform(get("/api/convocatorias").header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].universidad").value("Universidad Demo"));
    }

    @Test
    void contrasenaIncorrectaDevuelve401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciales(EMAIL, "otra")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void datosNoValidosDevuelven400ConDetalle() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciales("no-es-correo", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.email").exists())
                .andExpect(jsonPath("$.errores.password").exists());
    }

    @Test
    void sinTokenOConTokenAlteradoDevuelve401() throws Exception {
        mvc.perform(get("/api/convocatorias"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/convocatorias").header(HttpHeaders.AUTHORIZATION, "Bearer " + token() + "x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void estudianteNoAccedeARutasDeAdministracion() throws Exception {
        mvc.perform(get("/api/admin/reportes").header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isForbidden());
    }

    @Test
    void lasImagenesSeVenSinSesionPeroSoloElAdministradorLasSube() throws Exception {
        when(convenios.imagen(7L)).thenReturn(new byte[] { 1, 2, 3 });
        mvc.perform(get("/api/imagenes/universidades/7"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().bytes(new byte[] { 1, 2, 3 }));

        mvc.perform(multipart("/api/admin/convenios/1/imagen").file("archivo", new byte[] { 1 }))
                .andExpect(status().isUnauthorized());
        mvc.perform(multipart("/api/admin/convenios/1/imagen").file("archivo", new byte[] { 1 })
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isForbidden());
        verify(convenios, never()).subirImagen(any(), any());
    }

    @Test
    void trasCincoFallosSeBloqueaAunqueLaCuentaNoExista() throws Exception {
        String cuerpo = credenciales("nadie@uai.test", "mala");
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void desactivarLaCuentaInvalidaElTokenEmitido() throws Exception {
        String token = token();
        when(usuarios.buscarPorEmail(EMAIL)).thenReturn(Optional.empty());
        mvc.perform(get("/api/convocatorias").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    private String token() throws Exception {
        String respuesta = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credenciales(EMAIL, CLAVE)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private static String credenciales(String email, String password) {
        return "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password);
    }
}
