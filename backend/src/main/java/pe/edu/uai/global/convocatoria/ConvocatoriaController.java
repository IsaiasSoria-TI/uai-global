package pe.edu.uai.global.convocatoria;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.convocatoria.dto.ConvocatoriaResumenResponse;

@RestController
@RequestMapping("/api/convocatorias")
@RequiredArgsConstructor
public class ConvocatoriaController {

    private final ConvocatoriaService service;

    @GetMapping
    public List<ConvocatoriaResumenResponse> listar() {
        return service.listarVigentes();
    }
}
