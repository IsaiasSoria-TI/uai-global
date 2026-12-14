package pe.edu.uai.global.auth;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.auth.dto.ClaveTemporalResponse;
import pe.edu.uai.global.auth.dto.EstudianteResponse;

@RestController
@RequestMapping("/api/admin/estudiantes")
@RequiredArgsConstructor
public class EstudianteAdminController {

    private final CuentaService service;

    @GetMapping
    public List<EstudianteResponse> listar() {
        return service.estudiantes();
    }

    @PostMapping("/{id}/clave-temporal")
    public ClaveTemporalResponse claveTemporal(@PathVariable Long id) {
        return service.asignarClaveTemporal(id);
    }
}
