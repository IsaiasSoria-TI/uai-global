package pe.edu.uai.global.postulacion;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.almacen.Descarga;
import pe.edu.uai.global.postulacion.dto.DocumentoResponse;
import pe.edu.uai.global.postulacion.dto.ElegibilidadResponse;
import pe.edu.uai.global.postulacion.dto.PostulacionResponse;
import pe.edu.uai.global.postulacion.dto.PostularRequest;

@RestController
@RequestMapping("/api/estudiante")
@RequiredArgsConstructor
public class PostulacionController {

    private final PostulacionService service;

    @GetMapping("/convocatorias/{id}/elegibilidad")
    public ElegibilidadResponse elegibilidad(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.elegibilidad(jwt.getSubject(), id);
    }

    @GetMapping("/postulaciones")
    public List<PostulacionResponse> mias(@AuthenticationPrincipal Jwt jwt) {
        return service.mias(jwt.getSubject());
    }

    @PostMapping("/postulaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public PostulacionResponse postular(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PostularRequest request) {
        return service.postular(jwt.getSubject(), request.convocatoriaId());
    }

    @PostMapping("/postulaciones/{id}/enviar")
    public PostulacionResponse enviar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.enviar(jwt.getSubject(), id);
    }

    @PostMapping("/postulaciones/{id}/documentos")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentoResponse subir(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
            @RequestParam String tipo, @RequestParam MultipartFile archivo) {
        return service.subir(jwt.getSubject(), id, tipo, archivo);
    }

    @DeleteMapping("/postulaciones/{id}/documentos/{documentoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id, @PathVariable Long documentoId) {
        service.quitar(jwt.getSubject(), id, documentoId);
    }

    @GetMapping("/postulaciones/{id}/documentos/{documentoId}/archivo")
    public ResponseEntity<byte[]> descargar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
            @PathVariable Long documentoId) {
        return Descarga.pdf(service.descargar(jwt.getSubject(), id, documentoId));
    }
}
