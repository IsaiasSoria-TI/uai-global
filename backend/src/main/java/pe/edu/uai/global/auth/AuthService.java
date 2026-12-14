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

    public LoginResponse login(LoginRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));

        Usuario usuario = usuarios.buscarPorEmail(email).orElseThrow();
        String rol = usuario.getRol().getNombre().name();
        JwtService.Token token = jwtService.emitir(usuario.getEmail(), rol);

        return new LoginResponse(token.valor(), token.expiraEn(),
                new UsuarioResponse(usuario.getNombres(), usuario.getApellidos(), usuario.getEmail(), rol));
    }
}
