package pe.edu.uai.global.postulacion;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/estudiante/postulaciones")
@RequiredArgsConstructor
public class PostulacionController {

    private final PostulacionService service;

    // Pendiente: endpoints del módulo.
}
