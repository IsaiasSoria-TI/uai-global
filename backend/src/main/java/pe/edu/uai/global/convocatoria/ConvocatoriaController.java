package pe.edu.uai.global.convocatoria;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.convocatoria.dto.CatalogosResponse;
import pe.edu.uai.global.convocatoria.dto.ConvocatoriaResponse;

@RestController
@RequestMapping("/api/convocatorias")
@RequiredArgsConstructor
public class ConvocatoriaController {

    private final ConvocatoriaService service;

    @GetMapping
    public List<ConvocatoriaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/catalogos")
    public CatalogosResponse catalogos() {
        return service.catalogos();
    }

    @GetMapping("/{id}")
    public ConvocatoriaResponse detalle(@PathVariable Long id) {
        return service.detalle(id);
    }
}
