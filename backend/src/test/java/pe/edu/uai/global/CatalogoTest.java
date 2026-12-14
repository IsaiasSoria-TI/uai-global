package pe.edu.uai.global;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import pe.edu.uai.global.alerta.AlertaResponse;
import pe.edu.uai.global.alerta.AlertaService;
import pe.edu.uai.global.auth.Usuario;
import pe.edu.uai.global.auth.UsuarioRepository;
import pe.edu.uai.global.common.catalogo.Carrera;
import pe.edu.uai.global.common.catalogo.CarreraRepository;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;
import pe.edu.uai.global.convenio.Convenio;
import pe.edu.uai.global.convocatoria.Alcance;
import pe.edu.uai.global.convocatoria.Convocatoria;
import pe.edu.uai.global.convocatoria.ConvocatoriaRepository;
import pe.edu.uai.global.convocatoria.ConvocatoriaService;
import pe.edu.uai.global.convocatoria.EstadoConvocatoria;
import pe.edu.uai.global.convocatoria.EstadoVisible;
import pe.edu.uai.global.costo.CostoService;
import pe.edu.uai.global.costo.dto.DesgloseCostos;
import pe.edu.uai.global.postulacion.PostulacionRepository;

/** Reglas del catálogo: estado calculado, presupuesto, borradores ocultos y alertas. */
class CatalogoTest {

    private final Clock reloj = Clock.fixed(Instant.parse("2027-03-10T12:00:00Z"), ZoneId.of("America/Lima"));
    private final LocalDate hoy = LocalDate.of(2027, 3, 10);

    @Test
    void elEstadoVisibleSeCalculaSinGuardarse() {
        assertThat(convocatoria(1, 5).estadoVisible(hoy)).isEqualTo(EstadoVisible.PROXIMA);
        assertThat(convocatoria(-5, 0).estadoVisible(hoy)).isEqualTo(EstadoVisible.ABIERTA);
        Convocatoria vencida = convocatoria(-9, -1);
        assertThat(vencida.estadoVisible(hoy)).isEqualTo(EstadoVisible.CERRADA);
        assertThat(vencida.getEstado()).isEqualTo(EstadoConvocatoria.PUBLICADA);
    }

    @Test
    void elTotalSumaCostosUnicosYMensualesPorMes() {
        DesgloseCostos costos = DesgloseCostos.calcular(monto("1000"), monto("100"), monto("200.50"),
                monto("500"), monto("300"), monto("100"), 4);
        assertThat(costos.total()).isEqualByComparingTo("4900.50");
        assertThat(Alcance.de("Perú")).isEqualTo(Alcance.NACIONAL);
        assertThat(Alcance.de("Chile")).isEqualTo(Alcance.INTERNACIONAL);
    }

    @Test
    void unBorradorNoSePuedeConsultar() {
        ConvocatoriaRepository repositorio = mock(ConvocatoriaRepository.class);
        when(repositorio.findByIdAndEstadoIn(any(), any())).thenReturn(Optional.empty());
        ConvocatoriaService servicio = new ConvocatoriaService(repositorio, mock(CarreraRepository.class),
                mock(CostoService.class), reloj);
        assertThatThrownBy(() -> servicio.detalle(3L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void avisaNovedadesYCierresSoloDeSuCarrera() {
        Carrera sistemas = mock(Carrera.class);
        when(sistemas.getId()).thenReturn(1L);
        Usuario usuario = new Usuario();
        usuario.setId(9L);
        usuario.setCarrera(sistemas);

        Convocatoria suya = convocatoria(-2, 3);
        suya.setCarreras(Set.of(sistemas));
        suya.setPublicadoEn(reloj.instant());
        Convocatoria ajena = convocatoria(-2, 3);

        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        when(usuarios.buscarPorEmail("a@uai.test")).thenReturn(Optional.of(usuario));
        ConvocatoriaRepository repositorio = mock(ConvocatoriaRepository.class);
        when(repositorio.findByEstadoIn(any())).thenReturn(List.of(suya, ajena));

        var alertas = new AlertaService(usuarios, repositorio, mock(PostulacionRepository.class), reloj)
                .de("a@uai.test");

        assertThat(alertas).extracting(AlertaResponse::tipo)
                .containsExactly(AlertaResponse.Tipo.CIERRE, AlertaResponse.Tipo.NUEVA);
    }

    private Convocatoria convocatoria(int inicio, int cierre) {
        Convenio convenio = new Convenio();
        convenio.setActivo(true);
        Convocatoria c = new Convocatoria();
        c.setConvenio(convenio);
        c.setTitulo("Intercambio");
        c.setVacantes(2);
        c.setEstado(EstadoConvocatoria.PUBLICADA);
        c.setFechaInicioPostulacion(hoy.plusDays(inicio));
        c.setFechaCierrePostulacion(hoy.plusDays(cierre));
        return c;
    }

    private static BigDecimal monto(String valor) {
        return new BigDecimal(valor);
    }
}
