package pe.edu.uai.global.convocatoria;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.convocatoria.dto.ConvocatoriaAdminResponse;
import pe.edu.uai.global.convocatoria.dto.ConvocatoriaRequest;

@RestController
@RequestMapping("/api/admin/convocatorias")
@RequiredArgsConstructor
public class AdminConvocatoriaController {

    private final AdminConvocatoriaService service;

    @GetMapping
    public List<ConvocatoriaAdminResponse> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConvocatoriaAdminResponse crear(@Valid @RequestBody ConvocatoriaRequest datos) {
        return service.crear(datos);
    }

    @PutMapping("/{id}")
    public ConvocatoriaAdminResponse actualizar(@PathVariable Long id, @Valid @RequestBody ConvocatoriaRequest datos) {
        return service.actualizar(id, datos);
    }

    @PostMapping("/{id}/publicar")
    public ConvocatoriaAdminResponse publicar(@PathVariable Long id) {
        return service.publicar(id);
    }

    @PostMapping("/{id}/cerrar")
    public ConvocatoriaAdminResponse cerrar(@PathVariable Long id) {
        return service.cerrar(id);
    }

    @PostMapping("/{id}/duplicar")
    @ResponseStatus(HttpStatus.CREATED)
    public ConvocatoriaAdminResponse duplicar(@PathVariable Long id) {
        return service.duplicar(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
