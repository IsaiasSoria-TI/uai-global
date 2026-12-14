package pe.edu.uai.global.convenio;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/convenios")
@RequiredArgsConstructor
public class ConvenioController {

    private final ConvenioService service;

    // Pendiente: endpoints del módulo.
}
