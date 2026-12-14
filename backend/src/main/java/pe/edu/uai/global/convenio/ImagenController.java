package pe.edu.uai.global.convenio;

import java.time.Duration;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/** Lectura pública: la etiqueta img del navegador no puede enviar el token. */
@RestController
@RequestMapping("/api/imagenes")
@RequiredArgsConstructor
public class ImagenController {

    private final ConvenioService service;

    /** Cada imagen nueva cambia el parámetro «v» del enlace, así que se puede guardar en caché sin límite. */
    @GetMapping("/universidades/{id}")
    public ResponseEntity<byte[]> universidad(@PathVariable Long id) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                .body(service.imagen(id));
    }
}
