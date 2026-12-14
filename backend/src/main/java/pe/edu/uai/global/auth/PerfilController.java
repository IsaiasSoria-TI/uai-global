package pe.edu.uai.global.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.auth.dto.ActualizarPerfilRequest;
import pe.edu.uai.global.auth.dto.CambiarClaveRequest;
import pe.edu.uai.global.auth.dto.PerfilResponse;

/** Siempre opera sobre la cuenta del token: no recibe identificadores. */
@RestController
@RequestMapping("/api/perfil")
@RequiredArgsConstructor
public class PerfilController {

    private final CuentaService service;

    @GetMapping
    public PerfilResponse ver(@AuthenticationPrincipal Jwt jwt) {
        return service.perfil(jwt.getSubject());
    }

    @PutMapping
    public PerfilResponse actualizar(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ActualizarPerfilRequest request) {
        return service.actualizar(jwt.getSubject(), request);
    }

    @PutMapping("/clave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarClave(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CambiarClaveRequest request) {
        service.cambiarClave(jwt.getSubject(), request);
    }
}
