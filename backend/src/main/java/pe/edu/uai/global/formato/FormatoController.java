package pe.edu.uai.global.formato;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.almacen.Descarga;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FormatoController {

    private final FormatoService service;

    @GetMapping("/convocatorias/{id}/formatos")
    public List<FormatoResponse> listar(@PathVariable Long id, Authentication quien) {
        return service.listar(id, esAdmin(quien));
    }

    @GetMapping("/convocatorias/{id}/formatos/{formatoId}/archivo")
    public ResponseEntity<byte[]> descargar(@PathVariable Long id, @PathVariable Long formatoId,
            Authentication quien) {
        return Descarga.pdf(service.descargar(id, formatoId, esAdmin(quien)));
    }

    @PostMapping("/admin/convocatorias/{id}/formatos")
    @ResponseStatus(HttpStatus.CREATED)
    public FormatoResponse agregar(@PathVariable Long id, @RequestParam String nombre,
            @RequestParam(required = false) String url,
            @RequestParam(required = false) MultipartFile archivo) {
        return service.agregar(id, nombre, url, archivo);
    }

    @DeleteMapping("/admin/formatos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    private static boolean esAdmin(Authentication quien) {
        return quien.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
