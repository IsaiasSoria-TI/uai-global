package pe.edu.uai.global.costo;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.costo.dto.DestinoCosto;

@RestController
@RequestMapping("/api/costos")
@RequiredArgsConstructor
public class CostoController {

    private final DestinoCostoService service;

    /** Destinos con sus costos, para la calculadora. */
    @GetMapping("/destinos")
    public List<DestinoCosto> destinos() {
        return service.listar();
    }
}
