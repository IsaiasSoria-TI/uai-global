package pe.edu.uai.global.common.catalogo;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.auth.RegistroService;

/** Datos que necesita el formulario de registro, antes de iniciar sesión. */
@RestController
@RequestMapping("/api/publico")
@RequiredArgsConstructor
public class PublicoController {

    private final SedeRepository sedes;
    private final CarreraRepository carreras;
    private final RegistroService registro;

    @GetMapping("/sedes")
    public List<Opcion> sedes() {
        return sedes.findAll(Sort.by("nombre")).stream().map(s -> new Opcion(s.getId(), s.getNombre())).toList();
    }

    @GetMapping("/carreras")
    public List<Opcion> carreras() {
        return carreras.findAll(Sort.by("nombre")).stream().map(c -> new Opcion(c.getId(), c.getNombre())).toList();
    }

    @GetMapping("/configuracion")
    public Configuracion configuracion() {
        return new Configuracion(registro.dominio());
    }

    public record Opcion(Long id, String nombre) {
    }

    public record Configuracion(String dominioCorreo) {
    }
}
