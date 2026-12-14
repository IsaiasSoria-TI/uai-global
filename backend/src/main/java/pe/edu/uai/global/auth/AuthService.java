package pe.edu.uai.global.auth;

import java.util.Locale;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.auth.dto.LoginRequest;
import pe.edu.uai.global.auth.dto.LoginResponse;
import pe.edu.uai.global.auth.dto.UsuarioResponse;
import pe.edu.uai.global.security.JwtService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarios;
    private final JwtService jwtService;
    private final LoginIntentos intentos;

    public LoginResponse login(LoginRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        intentos.comprobar(email);
        try {
            if (request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
                throw new org.springframework.security.authentication.BadCredentialsException("Clave demasiado larga");
            }
            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
        } catch (org.springframework.security.core.AuthenticationException e) {
            intentos.registrarFallo(email);
            throw e;
        }
        intentos.limpiar(email);

        Usuario usuario = usuarios.buscarPorEmail(email).orElseThrow();
        String rol = usuario.getRol().getNombre().name();
        JwtService.Token token = jwtService.emitir(usuario.getEmail(), rol);

        return new LoginResponse(token.valor(), token.expiraEn(),
                new UsuarioResponse(usuario.getNombres(), usuario.getApellidos(), usuario.getEmail(), rol));
    }
}
