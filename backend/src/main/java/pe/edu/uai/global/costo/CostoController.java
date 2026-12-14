package pe.edu.uai.global.costo;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/costos")
@RequiredArgsConstructor
public class CostoController {

    private final CostoService service;

    // Pendiente: endpoints del módulo.
}
