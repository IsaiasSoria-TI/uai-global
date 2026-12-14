package pe.edu.uai.global.auth;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.uai.global.auth.dto.RegistroRequest;
import pe.edu.uai.global.common.catalogo.CarreraRepository;
import pe.edu.uai.global.common.catalogo.SedeRepository;
import pe.edu.uai.global.common.error.DatoInvalidoException;
import pe.edu.uai.global.common.error.ReglaNegocioException;

@Service
public class RegistroService {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final SedeRepository sedes;
    private final CarreraRepository carreras;
    private final PasswordEncoder passwordEncoder;
    private final String dominio;

    public RegistroService(UsuarioRepository usuarios, RolRepository roles, SedeRepository sedes,
            CarreraRepository carreras, PasswordEncoder passwordEncoder,
            @Value("${app.registro.dominio:autonomadeica.edu.pe}") String dominio) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.sedes = sedes;
        this.carreras = carreras;
        this.passwordEncoder = passwordEncoder;
        this.dominio = dominio.isBlank() ? "autonomadeica.edu.pe" : dominio.strip().toLowerCase(Locale.ROOT);
    }

    public String dominio() {
        return dominio;
    }

    @Transactional
    public void registrar(RegistroRequest request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        if (!email.endsWith("@" + dominio)) {
            throw new DatoInvalidoException("Use su correo institucional @" + dominio);
        }
        if (!request.password().equals(request.confirmacion())) {
            throw new DatoInvalidoException("Las contraseñas no coinciden");
        }
        PoliticaClave.validar(request.password());
        // Mensaje genérico a propósito: no confirma si el correo ya está registrado.
        if (usuarios.buscarPorEmail(email).isPresent()) {
            throw new ReglaNegocioException("No se pudo completar el registro. Si ya tiene una cuenta, "
                    + "inicie sesión o contacte a la oficina de convenios.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombres(request.nombres().strip());
        usuario.setApellidos(request.apellidos().strip());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setRol(roles.findByNombre(RolNombre.ESTUDIANTE).orElseThrow());
        usuario.setSede(sedes.findById(request.sedeId())
                .orElseThrow(() -> new DatoInvalidoException("La sede no existe")));
        usuario.setCarrera(carreras.findById(request.carreraId())
                .orElseThrow(() -> new DatoInvalidoException("La carrera no existe")));
        usuario.setNivel(request.nivel());
        usuario.setCiclo(request.ciclo());
        usuario.setActivo(true);
        usuarios.save(usuario);
    }
}
