package pe.edu.uai.global.auth;

import java.security.SecureRandom;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.auth.dto.ActualizarPerfilRequest;
import pe.edu.uai.global.auth.dto.CambiarClaveRequest;
import pe.edu.uai.global.auth.dto.ClaveTemporalResponse;
import pe.edu.uai.global.auth.dto.EstudianteResponse;
import pe.edu.uai.global.auth.dto.PerfilResponse;
import pe.edu.uai.global.common.error.DatoInvalidoException;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;

/** Perfil propio y gestión de cuentas de estudiantes. */
@Service
@RequiredArgsConstructor
public class CuentaService {

    private static final String LETRAS = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ";
    private static final String NUMEROS = "23456789";

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final LoginIntentos intentos;
    private final SecureRandom azar = new SecureRandom();

    @Transactional(readOnly = true)
    public PerfilResponse perfil(String email) {
        return aPerfil(buscar(email));
    }

    @Transactional
    public PerfilResponse actualizar(String email, ActualizarPerfilRequest request) {
        Usuario usuario = buscar(email);
        if (usuario.getRol().getNombre() != RolNombre.ESTUDIANTE) {
            throw new DatoInvalidoException("Solo los estudiantes tienen nivel y ciclo");
        }
        usuario.setNivel(request.nivel());
        usuario.setCiclo(request.ciclo());
        return aPerfil(usuario);
    }

    @Transactional
    public void cambiarClave(String email, CambiarClaveRequest request) {
        intentos.comprobar(email);
        Usuario usuario = buscar(email);
        if (PoliticaClave.excede(request.actual())
                || !passwordEncoder.matches(request.actual(), usuario.getPasswordHash())) {
            intentos.registrarFallo(email);
            throw new DatoInvalidoException("La contraseña actual no es correcta");
        }
        PoliticaClave.validar(request.nueva());
        usuario.setPasswordHash(passwordEncoder.encode(request.nueva()));
        usuario.setClaveTemporal(false);
        intentos.limpiar(email);
    }

    @Transactional(readOnly = true)
    public List<EstudianteResponse> estudiantes() {
        return usuarios.listarEstudiantes().stream()
                .map(u -> new EstudianteResponse(u.getId(), u.getNombres(), u.getApellidos(), u.getEmail(),
                        u.getSede() == null ? null : u.getSede().getNombre(),
                        u.getCarrera() == null ? null : u.getCarrera().getNombre(),
                        u.getNivel(), u.getCiclo(), u.isActivo()))
                .toList();
    }

    /** La clave se devuelve una sola vez para que la oficina la entregue en persona. */
    @Transactional
    public ClaveTemporalResponse asignarClaveTemporal(Long id) {
        Usuario usuario = usuarios.findById(id)
                .filter(u -> u.getRol().getNombre() == RolNombre.ESTUDIANTE)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estudiante no encontrado"));
        StringBuilder clave = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            String origen = i % 3 == 2 ? NUMEROS : LETRAS;
            clave.append(origen.charAt(azar.nextInt(origen.length())));
        }
        usuario.setPasswordHash(passwordEncoder.encode(clave));
        usuario.setClaveTemporal(true);
        intentos.limpiar(usuario.getEmail());
        return new ClaveTemporalResponse(clave.toString());
    }

    private Usuario buscar(String email) {
        return usuarios.buscarPorEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private static PerfilResponse aPerfil(Usuario u) {
        return new PerfilResponse(u.getNombres(), u.getApellidos(), u.getEmail(), u.getRol().getNombre().name(),
                u.getSede() == null ? null : u.getSede().getNombre(),
                u.getCarrera() == null ? null : u.getCarrera().getNombre(),
                u.getNivel(), u.getCiclo(), u.isClaveTemporal());
    }
}
