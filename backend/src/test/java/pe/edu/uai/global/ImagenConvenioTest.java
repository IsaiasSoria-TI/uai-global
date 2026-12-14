package pe.edu.uai.global;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import jakarta.validation.Validation;
import pe.edu.uai.global.convenio.Convenio;
import pe.edu.uai.global.convenio.ConvenioRepository;
import pe.edu.uai.global.convenio.ConvenioService;
import pe.edu.uai.global.convenio.ImagenUniversidad;
import pe.edu.uai.global.convenio.ImagenUniversidadRepository;
import pe.edu.uai.global.convenio.Universidad;
import pe.edu.uai.global.convenio.UniversidadRepository;
import pe.edu.uai.global.convenio.dto.ConvenioRequest;
import pe.edu.uai.global.costo.CostoDestinoRepository;
import pe.edu.uai.global.costo.CostoService;

/** Imagen de la universidad de un convenio: subida, reemplazo y limpieza. */
class ImagenConvenioTest {

    private static final byte[] JPEG = { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 1, 2 };

    private final ConvenioRepository convenios = mock(ConvenioRepository.class);
    private final ImagenUniversidadRepository imagenes = mock(ImagenUniversidadRepository.class);
    private final Universidad universidad = new Universidad();
    private final ConvenioService servicio = new ConvenioService(convenios, mock(UniversidadRepository.class),
            mock(CostoDestinoRepository.class), mock(CostoService.class), imagenes);

    @BeforeEach
    void preparar() {
        universidad.setId(7L);
        Convenio convenio = new Convenio();
        convenio.setId(1L);
        convenio.setUniversidad(universidad);
        when(convenios.findById(1L)).thenReturn(Optional.of(convenio));
    }

    @Test
    void laImagenSubidaQuedaEnlazadaYElEnlaceSePuedeVolverAGuardar() {
        servicio.subirImagen(1L, archivo(JPEG));

        ArgumentCaptor<ImagenUniversidad> guardada = ArgumentCaptor.forClass(ImagenUniversidad.class);
        verify(imagenes).save(guardada.capture());
        assertThat(guardada.getValue().getUniversidadId()).isEqualTo(7L);
        assertThat(guardada.getValue().getContenido()).isEqualTo(JPEG);
        assertThat(universidad.getImagenUrl()).matches("/api/imagenes/universidades/7\\?v=\\d+");

        try (var fabrica = Validation.buildDefaultValidatorFactory()) {
            assertThat(fabrica.getValidator().validate(datos(universidad.getImagenUrl()))).isEmpty();
            assertThat(fabrica.getValidator().validate(datos("/api/otra/ruta"))).hasSize(1);
        }
        servicio.actualizar(1L, datos(universidad.getImagenUrl()));
        verify(imagenes, never()).deleteById(any());
    }

    @Test
    void soloSeAceptanJpegDeHasta2Mb() {
        byte[] svg = "<svg onload=\"alert(1)\"/>".getBytes();
        byte[] grande = new byte[2 * 1024 * 1024 + 1];
        System.arraycopy(JPEG, 0, grande, 0, JPEG.length);

        assertThatThrownBy(() -> servicio.subirImagen(1L, archivo(svg))).hasMessageContaining("JPEG");
        assertThatThrownBy(() -> servicio.subirImagen(1L, archivo(new byte[0]))).hasMessageContaining("JPEG");
        assertThatThrownBy(() -> servicio.subirImagen(1L, archivo(grande))).hasMessageContaining("2 MB");
        assertThatThrownBy(() -> servicio.subirImagen(99L, archivo(JPEG))).hasMessageContaining("no encontrado");
        verify(imagenes, never()).save(any());
    }

    @Test
    void alQuitarlaOUsarUnEnlaceSeBorraLaSubida() {
        servicio.actualizar(1L, datos("https://ejemplo.test/foto.jpg"));
        verify(imagenes).deleteById(7L);
    }

    private static MockMultipartFile archivo(byte[] contenido) {
        return new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", contenido);
    }

    private static ConvenioRequest datos(String imagenUrl) {
        BigDecimal cero = BigDecimal.ZERO;
        return new ConvenioRequest("CONV-1", LocalDate.of(2027, 1, 1), LocalDate.of(2028, 1, 1), true, "Beca",
                null, null, "Universidad Demo", "Chile", "Santiago", null, imagenUrl, null, cero, cero, cero, cero,
                cero, cero);
    }
}
