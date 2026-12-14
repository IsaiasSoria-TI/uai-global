package pe.edu.uai.global;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import pe.edu.uai.global.almacen.AlmacenArchivos;
import pe.edu.uai.global.almacen.AlmacenLocal;
import pe.edu.uai.global.almacen.ArchivoPdf;
import pe.edu.uai.global.auth.Usuario;
import pe.edu.uai.global.auth.UsuarioRepository;
import pe.edu.uai.global.common.catalogo.Carrera;
import pe.edu.uai.global.common.catalogo.Nivel;
import pe.edu.uai.global.common.error.DatoInvalidoException;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;
import pe.edu.uai.global.common.error.ReglaNegocioException;
import pe.edu.uai.global.convenio.Convenio;
import pe.edu.uai.global.convocatoria.Convocatoria;
import pe.edu.uai.global.convocatoria.ConvocatoriaRepository;
import pe.edu.uai.global.convocatoria.EstadoConvocatoria;
import pe.edu.uai.global.formato.FormatoRepository;
import pe.edu.uai.global.postulacion.DocumentoRepository;
import pe.edu.uai.global.postulacion.EstadoPostulacion;
import pe.edu.uai.global.postulacion.Postulacion;
import pe.edu.uai.global.postulacion.PostulacionRepository;
import pe.edu.uai.global.postulacion.PostulacionService;
import pe.edu.uai.global.postulacion.RevisionService;
import pe.edu.uai.global.postulacion.dto.CambiarEstadoRequest;

/** Quién puede postular, propiedad de los datos, archivos y vacantes. */
class PostulacionTest {

    private static final String EMAIL = "a@uai.test";

    private final Clock reloj = Clock.fixed(Instant.parse("2027-03-10T12:00:00Z"), ZoneId.of("America/Lima"));
    private final PostulacionRepository postulaciones = mock(PostulacionRepository.class);
    private final DocumentoRepository documentos = mock(DocumentoRepository.class);
    private final ConvocatoriaRepository convocatorias = mock(ConvocatoriaRepository.class);
    private final AlmacenArchivos almacen = mock(AlmacenArchivos.class);
    private final Usuario usuario = new Usuario();
    private Convocatoria convocatoria;
    private PostulacionService servicio;

    @BeforeEach
    void preparar() {
        Carrera sistemas = mock(Carrera.class);
        when(sistemas.getId()).thenReturn(1L);
        usuario.setId(9L);
        usuario.setCarrera(sistemas);
        usuario.setNivel(Nivel.PREGRADO);
        usuario.setCiclo(7);

        Convenio convenio = new Convenio();
        convenio.setActivo(true);
        convocatoria = new Convocatoria();
        convocatoria.setId(5L);
        convocatoria.setConvenio(convenio);
        convocatoria.setEstado(EstadoConvocatoria.PUBLICADA);
        convocatoria.setFechaInicioPostulacion(LocalDate.of(2027, 3, 1));
        convocatoria.setFechaCierrePostulacion(LocalDate.of(2027, 3, 30));
        convocatoria.setCarreras(Set.of(sistemas));
        convocatoria.setVacantes(1);

        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        when(usuarios.buscarPorEmail(EMAIL)).thenReturn(Optional.of(usuario));
        when(convocatorias.findById(5L)).thenReturn(Optional.of(convocatoria));
        servicio = new PostulacionService(postulaciones, documentos, convocatorias, mock(FormatoRepository.class),
                usuarios, almacen, reloj);
    }

    @Test
    void soloPostulaQuienCumpleLasCondiciones() {
        assertThat(servicio.elegibilidad(EMAIL, 5L).puedePostular()).isTrue();
        usuario.setCiclo(5);
        assertThat(servicio.elegibilidad(EMAIL, 5L).motivo()).contains("ciclo 6");
        usuario.setCiclo(7);
        usuario.setNivel(Nivel.POSGRADO);
        assertThatThrownBy(() -> servicio.postular(EMAIL, 5L)).isInstanceOf(ReglaNegocioException.class);
        usuario.setNivel(Nivel.PREGRADO);
        convocatoria.setFechaCierrePostulacion(LocalDate.of(2027, 3, 9));
        assertThatThrownBy(() -> servicio.postular(EMAIL, 5L)).hasMessageContaining("no está abierta");
    }

    @Test
    void noSePostulaDosVeces() {
        when(postulaciones.findByUsuarioIdAndConvocatoriaId(9L, 5L)).thenReturn(Optional.of(new Postulacion()));
        assertThatThrownBy(() -> servicio.postular(EMAIL, 5L)).hasMessageContaining("Ya postuló");
    }

    @Test
    void unaPostulacionAjenaNoExisteParaElEstudiante() {
        when(postulaciones.findByIdAndUsuarioId(3L, 9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.descargar(EMAIL, 3L, 1L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        assertThatThrownBy(() -> servicio.quitar(EMAIL, 3L, 1L)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(almacen, never()).leer(any());
        verify(almacen, never()).borrar(any());
    }

    @Test
    void soloAceptaPdfPorSuContenido() {
        assertThat(ArchivoPdf.de(archivo("../../nota final.pdf", "%PDF-1.7\n...\n%%EOF")).nombre())
                .isEqualTo("nota final.pdf");
        assertThatThrownBy(() -> ArchivoPdf.de(archivo("falso.pdf", "<svg onload=alert(1)>")))
                .isInstanceOf(DatoInvalidoException.class);
        assertThatThrownBy(() -> ArchivoPdf.de(archivo("grande.pdf", "%PDF-" + "x".repeat(ArchivoPdf.MAXIMO_BYTES))))
                .hasMessageContaining("5 MB");
    }

    @Test
    void elAlmacenLocalNoSaleDeSuCarpeta(@TempDir Path carpeta) {
        AlmacenLocal local = new AlmacenLocal(carpeta);
        local.guardar("a/b.pdf", new byte[] { 1 });
        assertThat(local.leer("a/b.pdf")).containsExactly(1);
        assertThatThrownBy(() -> local.leer("../fuera.pdf")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void noSeAceptanMasPostulantesQueVacantes() {
        Postulacion postulacion = new Postulacion();
        postulacion.setEstado(EstadoPostulacion.ENVIADA);
        postulacion.setConvocatoria(convocatoria);
        when(postulaciones.findById(3L)).thenReturn(Optional.of(postulacion));
        when(convocatorias.bloquear(5L)).thenReturn(Optional.of(convocatoria));
        when(postulaciones.countByConvocatoriaIdAndEstado(5L, EstadoPostulacion.ACEPTADA)).thenReturn(1L);
        RevisionService revision = new RevisionService(postulaciones, documentos, convocatorias, almacen);

        assertThatThrownBy(() -> revision.cambiarEstado(3L,
                new CambiarEstadoRequest(EstadoPostulacion.ACEPTADA, null))).hasMessageContaining("vacantes");
        assertThatThrownBy(() -> revision.cambiarEstado(3L,
                new CambiarEstadoRequest(EstadoPostulacion.RECHAZADA, " "))).hasMessageContaining("motivo");
        assertThat(postulacion.getEstado()).isEqualTo(EstadoPostulacion.ENVIADA);
    }

    private static MockMultipartFile archivo(String nombre, String contenido) {
        return new MockMultipartFile("archivo", nombre, "application/pdf", contenido.getBytes());
    }
}
