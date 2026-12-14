package pe.edu.uai.global.postulacion;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.almacen.Descarga;
import pe.edu.uai.global.postulacion.dto.CambiarEstadoRequest;
import pe.edu.uai.global.postulacion.dto.PostulacionAdminResponse;

@RestController
@RequestMapping("/api/admin/postulaciones")
@RequiredArgsConstructor
public class RevisionController {

    private final RevisionService service;

    @GetMapping
    public List<PostulacionAdminResponse> listar() {
        return service.listar();
    }

    @PutMapping("/{id}/estado")
    public PostulacionAdminResponse cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody CambiarEstadoRequest request) {
        return service.cambiarEstado(id, request);
    }

    @GetMapping("/{id}/documentos/{documentoId}/archivo")
    public ResponseEntity<byte[]> descargar(@PathVariable Long id, @PathVariable Long documentoId) {
        return Descarga.pdf(service.descargar(id, documentoId));
    }
}
