package pe.edu.uai.global;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import pe.edu.uai.global.auth.AuthController;
import pe.edu.uai.global.auth.AuthService;
import pe.edu.uai.global.auth.CuentaService;
import pe.edu.uai.global.auth.EstudianteAdminController;
import pe.edu.uai.global.auth.LoginIntentos;
import pe.edu.uai.global.auth.PerfilController;
import pe.edu.uai.global.auth.RegistroService;
import pe.edu.uai.global.auth.RolNombre;
import pe.edu.uai.global.auth.RolRepository;
import pe.edu.uai.global.auth.Usuario;
import pe.edu.uai.global.auth.UsuarioRepository;
import pe.edu.uai.global.common.catalogo.Carrera;
import pe.edu.uai.global.common.catalogo.CarreraRepository;
import pe.edu.uai.global.common.catalogo.Sede;
import pe.edu.uai.global.common.catalogo.SedeRepository;
import pe.edu.uai.global.config.AppConfig;
import pe.edu.uai.global.config.JwtProperties;
import pe.edu.uai.global.security.JwtService;
import pe.edu.uai.global.security.SecurityConfig;
import pe.edu.uai.global.security.UsuarioDetailsService;

/** Registro, bloqueo por intentos, perfil y permisos por rol, con repositorios simulados. */
@WebMvcTest(controllers = { AuthController.class, PerfilController.class, EstudianteAdminController.class },
        properties = "app.jwt.secret=clave-solo-para-pruebas-automaticas-0123456789")
@Import({ SecurityConfig.class, AppConfig.class, JwtService.class, UsuarioDetailsService.class,
        AuthService.class, RegistroService.class, CuentaService.class, LoginIntentos.class })
@EnableConfigurationProperties(JwtProperties.class)
class CuentasTest {

    private static final String CLAVE = "Clave1234";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwt;

    @MockitoBean
    private UsuarioRepository usuarios;
    @MockitoBean
    private RolRepository roles;
    @MockitoBean
    private SedeRepository sedes;
    @MockitoBean
    private CarreraRepository carreras;

    @BeforeEach
    void preparar() {
        when(roles.findByNombre(RolNombre.ESTUDIANTE))
                .thenReturn(Optional.of(new RolDePrueba(RolNombre.ESTUDIANTE)));
        when(sedes.findById(1L)).thenReturn(Optional.of(mock(Sede.class)));
        when(carreras.findById(1L)).thenReturn(Optional.of(mock(Carrera.class)));
    }

    @Test
    void registroAsignaRolEstudianteYCifraLaClave() throws Exception {
        registrar("nuevo@autonomadeica.edu.pe", CLAVE, CLAVE).andExpect(status().isCreated());

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(guardado.capture());
        assertThat(guardado.getValue().getRol().getNombre()).isEqualTo(RolNombre.ESTUDIANTE);
        assertThat(passwordEncoder.matches(CLAVE, guardado.getValue().getPasswordHash())).isTrue();
    }

    @Test
    void registroRechazaOtroDominioClaveDebilYConfirmacionDistinta() throws Exception {
        registrar("alguien@gmail.com", CLAVE, CLAVE).andExpect(status().isBadRequest());
        registrar("a@autonomadeica.edu.pe", "sololetras", "sololetras").andExpect(status().isBadRequest());
        registrar("a@autonomadeica.edu.pe", CLAVE, CLAVE + "x").andExpect(status().isBadRequest());
        verify(usuarios, never()).save(any());
    }

    @Test
    void trasCincoFallosSeBloqueaAunqueLaCuentaNoExista() throws Exception {
        for (int i = 0; i < 5; i++) {
            login("nadie@uai.test", "mala").andExpect(status().isUnauthorized());
        }
        login("nadie@uai.test", "mala").andExpect(status().isTooManyRequests());
    }

    @Test
    void cuentaInactivaNoIniciaSesionNiUsaSuToken() throws Exception {
        Usuario usuario = usuario("baja@uai.test", RolNombre.ESTUDIANTE, false);
        login(usuario.getEmail(), CLAVE).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/perfil").header(HttpHeaders.AUTHORIZATION, token(usuario)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cambiarClaveExigeLaActual() throws Exception {
        Usuario usuario = usuario("alumno@uai.test", RolNombre.ESTUDIANTE, true);
        cambiarClave(usuario, "otra").andExpect(status().isBadRequest());
        cambiarClave(usuario, CLAVE).andExpect(status().isNoContent());
        assertThat(passwordEncoder.matches("Nueva1234", usuario.getPasswordHash())).isTrue();
    }

    @Test
    void soloElAdministradorAsignaClavesTemporales() throws Exception {
        Usuario alumno = usuario("alumno2@uai.test", RolNombre.ESTUDIANTE, true);
        Usuario admin = usuario("jefa@uai.test", RolNombre.ADMIN, true);
        when(usuarios.findById(7L)).thenReturn(Optional.of(alumno));

        mvc.perform(post("/api/admin/estudiantes/7/clave-temporal").header(HttpHeaders.AUTHORIZATION, token(alumno)))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/estudiantes/7/clave-temporal").header(HttpHeaders.AUTHORIZATION, token(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clave").isNotEmpty());
        assertThat(alumno.isClaveTemporal()).isTrue();
    }

    private Usuario usuario(String email, RolNombre rol, boolean activo) {
        Usuario usuario = new Usuario();
        usuario.setNombres("Prueba");
        usuario.setApellidos("Uno");
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(CLAVE));
        usuario.setRol(new RolDePrueba(rol));
        usuario.setActivo(activo);
        when(usuarios.buscarPorEmail(email)).thenReturn(Optional.of(usuario));
        return usuario;
    }

    private String token(Usuario usuario) {
        return "Bearer " + jwt.emitir(usuario.getEmail(), usuario.getRol().getNombre().name()).valor();
    }

    private ResultActions login(String email, String clave) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, clave)));
    }

    private ResultActions cambiarClave(Usuario usuario, String actual) throws Exception {
        return mvc.perform(put("/api/perfil/clave").header(HttpHeaders.AUTHORIZATION, token(usuario))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"actual\":\"%s\",\"nueva\":\"Nueva1234\"}".formatted(actual)));
    }

    private ResultActions registrar(String email, String clave, String confirmacion) throws Exception {
        return mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("""
                {"nombres":"Ana","apellidos":"Ríos","email":"%s","password":"%s","confirmacion":"%s",
                 "sedeId":1,"carreraId":1,"nivel":"PREGRADO","ciclo":7,"rol":"ADMIN"}"""
                .formatted(email, clave, confirmacion)));
    }
}
