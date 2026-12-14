package pe.edu.uai.global;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;

import pe.edu.uai.global.almacen.AlmacenArchivos;
import pe.edu.uai.global.auth.UsuarioRepository;
import pe.edu.uai.global.auth.dto.LoginRequest;
import pe.edu.uai.global.common.catalogo.Carrera;
import pe.edu.uai.global.common.catalogo.CarreraRepository;
import pe.edu.uai.global.common.catalogo.CarreraRequest;
import pe.edu.uai.global.common.catalogo.CarreraService;
import pe.edu.uai.global.common.catalogo.Nivel;
import pe.edu.uai.global.convenio.Convenio;
import pe.edu.uai.global.convenio.ConvenioRepository;
import pe.edu.uai.global.convenio.Universidad;
import pe.edu.uai.global.convenio.dto.ConvenioRequest;
import pe.edu.uai.global.convocatoria.AdminConvocatoriaService;
import pe.edu.uai.global.convocatoria.Convocatoria;
import pe.edu.uai.global.convocatoria.ConvocatoriaRepository;
import pe.edu.uai.global.convocatoria.EstadoConvocatoria;
import pe.edu.uai.global.convocatoria.Modalidad;
import pe.edu.uai.global.convocatoria.dto.ConvocatoriaRequest;
import pe.edu.uai.global.formato.FormatoRepository;
import pe.edu.uai.global.postulacion.EstadoPostulacion;
import pe.edu.uai.global.postulacion.PostulacionRepository;
import pe.edu.uai.global.postulacion.dto.CambiarEstadoRequest;
import pe.edu.uai.global.postulacion.dto.PostularRequest;

/** Reglas de publicación, borrado y duplicado, y carreras en uso. */
class AdminTest {

    private final Clock reloj = Clock.fixed(Instant.parse("2027-03-10T12:00:00Z"), ZoneId.of("America/Lima"));
    private final ConvocatoriaRepository convocatorias = mock(ConvocatoriaRepository.class);
    private final PostulacionRepository postulaciones = mock(PostulacionRepository.class);
    private final Convocatoria convocatoria = new Convocatoria();
    private final ConvenioRepository convenios = mock(ConvenioRepository.class);
    private AdminConvocatoriaService servicio;

    @BeforeEach
    void preparar() {
        Universidad universidad = new Universidad();
        universidad.setPais("Chile");
        Convenio convenio = new Convenio();
        convenio.setActivo(true);
        convenio.setUniversidad(universidad);
        convocatoria.setId(5L);
        convocatoria.setConvenio(convenio);
        convocatoria.setTitulo("Intercambio");
        convocatoria.setEstado(EstadoConvocatoria.BORRADOR);
        convocatoria.setFechaInicioPostulacion(LocalDate.of(2027, 3, 1));
        convocatoria.setFechaCierrePostulacion(LocalDate.of(2027, 3, 30));
        when(convocatorias.findById(5L)).thenReturn(Optional.of(convocatoria));
        when(convenios.findById(1L)).thenReturn(Optional.of(convenio));
        when(convocatorias.save(any())).thenAnswer(i -> i.getArgument(0));
        servicio = new AdminConvocatoriaService(convocatorias, convenios,
                mock(CarreraRepository.class), postulaciones, mock(FormatoRepository.class),
                mock(AlmacenArchivos.class), reloj);
    }

    @Test
    void publicarExigeCarrerasYCierreVigente() {
        assertThatThrownBy(() -> servicio.publicar(5L)).hasMessageContaining("carrera");
        convocatoria.setCarreras(Set.of(mock(Carrera.class)));
        convocatoria.setFechaCierrePostulacion(LocalDate.of(2027, 3, 9));
        assertThatThrownBy(() -> servicio.publicar(5L)).hasMessageContaining("cierre");
        convocatoria.setFechaCierrePostulacion(LocalDate.of(2027, 3, 30));
        assertThat(servicio.publicar(5L).estado()).isEqualTo(EstadoConvocatoria.PUBLICADA);
        assertThat(convocatoria.getPublicadoEn()).isEqualTo(reloj.instant());
    }

    @Test
    void lasVacantesNoBajanDeLasAceptadas() {
        when(postulaciones.countByConvocatoriaIdAndEstado(5L, EstadoPostulacion.ACEPTADA)).thenReturn(2L);
        assertThatThrownBy(() -> servicio.actualizar(5L, datos(1))).hasMessageContaining("aceptadas");
        assertThat(servicio.actualizar(5L, datos(2)).vacantes()).isEqualTo(2);
    }

    private static ConvocatoriaRequest datos(int vacantes) {
        return new ConvocatoriaRequest(1L, "Intercambio", "Un semestre", "2027-I", vacantes,
                LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 30), Set.of(), 5, Nivel.PREGRADO,
                Modalidad.PRESENCIAL, false, null, null, null, null);
    }

    /** Sin mensaje propio, la validación respondería en el idioma del navegador. */
    @Test
    void todasLasValidacionesTienenMensajePropio() {
        try (var fabrica = Validation.buildDefaultValidatorFactory()) {
            for (Class<?> peticion : List.of(LoginRequest.class, ConvenioRequest.class, ConvocatoriaRequest.class,
                    CarreraRequest.class, PostularRequest.class, CambiarEstadoRequest.class)) {
                var propiedades = fabrica.getValidator().getConstraintsForClass(peticion).getConstrainedProperties();
                assertThat(propiedades).isNotEmpty();
                assertThat(propiedades).flatExtracting(p -> p.getConstraintDescriptors())
                        .allSatisfy(c -> assertThat(c.getMessageTemplate()).doesNotStartWith("{"));
            }
        }
    }

    @Test
    void soloSeEliminanBorradoresSinPostulaciones() {
        when(postulaciones.countByConvocatoriaId(5L)).thenReturn(1L);
        assertThatThrownBy(() -> servicio.eliminar(5L)).hasMessageContaining("postulaciones");
        convocatoria.setEstado(EstadoConvocatoria.PUBLICADA);
        assertThatThrownBy(() -> servicio.eliminar(5L)).hasMessageContaining("borradores");
        verify(convocatorias, never()).delete(any());
    }

    @Test
    void laCopiaEsUnBorrador() {
        convocatoria.setEstado(EstadoConvocatoria.PUBLICADA);
        convocatoria.setPublicadoEn(reloj.instant());
        var copia = servicio.duplicar(5L);
        assertThat(copia.estado()).isEqualTo(EstadoConvocatoria.BORRADOR);
        assertThat(copia.titulo()).isEqualTo("Intercambio (copia)");
    }

    @Test
    void noSeEliminaUnaCarreraEnUso() {
        CarreraRepository carreras = mock(CarreraRepository.class);
        when(carreras.findById(1L)).thenReturn(Optional.of(new Carrera()));
        when(carreras.contarConvocatorias(1L)).thenReturn(2L);
        var servicioCarreras = new CarreraService(carreras, mock(UsuarioRepository.class));

        assertThatThrownBy(() -> servicioCarreras.eliminar(1L)).hasMessageContaining("en uso");
        verify(carreras, never()).delete(any());
    }
}
