package pe.edu.uai.global.convenio;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.convenio.dto.ConvenioRequest;
import pe.edu.uai.global.convenio.dto.ConvenioResponse;

@RestController
@RequestMapping("/api/admin/convenios")
@RequiredArgsConstructor
public class ConvenioController {

    private final ConvenioService service;

    @GetMapping
    public List<ConvenioResponse> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConvenioResponse crear(@Valid @RequestBody ConvenioRequest datos) {
        return service.crear(datos);
    }

    @PutMapping("/{id}")
    public ConvenioResponse actualizar(@PathVariable Long id, @Valid @RequestBody ConvenioRequest datos) {
        return service.actualizar(id, datos);
    }

    @PostMapping("/{id}/imagen")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void subirImagen(@PathVariable Long id, @RequestParam MultipartFile archivo) {
        service.subirImagen(id, archivo);
    }
}
