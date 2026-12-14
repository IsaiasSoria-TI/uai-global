package pe.edu.uai.global.convocatoria;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.common.catalogo.Carrera;
import pe.edu.uai.global.common.catalogo.CarreraRepository;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;
import pe.edu.uai.global.convenio.Universidad;
import pe.edu.uai.global.convocatoria.dto.CatalogosResponse;
import pe.edu.uai.global.convocatoria.dto.ConvocatoriaResponse;
import pe.edu.uai.global.costo.CostoService;
import pe.edu.uai.global.costo.dto.DesgloseCostos;

@Service
@RequiredArgsConstructor
public class ConvocatoriaService {

    /** Los borradores nunca salen por estas consultas. */
    private static final List<EstadoConvocatoria> VISIBLES =
            List.of(EstadoConvocatoria.PUBLICADA, EstadoConvocatoria.CERRADA);

    private final ConvocatoriaRepository repository;
    private final CarreraRepository carreras;
    private final CostoService costos;
    private final Clock clock;

    /** Abiertas primero, luego próximas y cerradas; dentro de cada grupo, por fecha de cierre. */
    @Transactional(readOnly = true)
    public List<ConvocatoriaResponse> listar() {
        return aRespuestas(repository.findByEstadoIn(VISIBLES)).stream()
                .sorted(Comparator.comparing(ConvocatoriaResponse::estado)
                        .thenComparing(ConvocatoriaResponse::fechaCierrePostulacion))
                .toList();
    }

    @Transactional(readOnly = true)
    public ConvocatoriaResponse detalle(Long id) {
        Convocatoria convocatoria = repository.findByIdAndEstadoIn(id, VISIBLES)
                .orElseThrow(() -> new RecursoNoEncontradoException("Convocatoria no encontrada"));
        return aRespuestas(List.of(convocatoria)).getFirst();
    }

    @Transactional(readOnly = true)
    public CatalogosResponse catalogos() {
        List<ConvocatoriaResponse> todas = listar();
        return new CatalogosResponse(
                carreras.findAll(Sort.by("nombre")).stream().map(Carrera::getNombre).toList(),
                distintos(todas, ConvocatoriaResponse::periodo),
                distintos(todas, ConvocatoriaResponse::pais),
                distintos(todas, ConvocatoriaResponse::categoriaBeneficio));
    }

    public List<ConvocatoriaResponse> aRespuestas(List<Convocatoria> convocatorias) {
        LocalDate hoy = LocalDate.now(clock);
        var mensuales = costos.mensuales(convocatorias.stream()
                .map(c -> c.getConvenio().getUniversidad().getId()).distinct().toList());
        return convocatorias.stream().map(c -> aRespuesta(c, hoy, mensuales)).toList();
    }

    private static ConvocatoriaResponse aRespuesta(Convocatoria c, LocalDate hoy,
            Map<Long, Map<String, BigDecimal>> mensuales) {
        var convenio = c.getConvenio();
        Universidad u = convenio.getUniversidad();
        return new ConvocatoriaResponse(c.getId(), c.getTitulo(), c.getDescripcion(), c.getPeriodo(),
                u.getNombre(), u.getCiudad(), u.getPais(), u.getImagenUrl(), u.getClima(),
                Alcance.de(u.getPais()), c.estadoVisible(hoy), convenio.getCategoriaBeneficio(),
                convenio.getDescripcionBeneficio(), convenio.getCondicionesViaje(), c.getVacantes(),
                c.getFechaInicioPostulacion(), c.getFechaCierrePostulacion(),
                c.getCarreras().stream().map(Carrera::getNombre).sorted().toList(), c.getNivel(),
                c.getModalidad(), c.isDobleTitulacion(), c.cicloMinimoEfectivo(), c.getIdiomaRequerido(),
                c.getRequisitosAcademicos(), c.getRutaConvalidacion(),
                costosDe(c, mensuales.getOrDefault(u.getId(), Map.of())));
    }

    /** La modalidad COIL es en línea: no genera costos de viaje ni de estadía. */
    private static DesgloseCostos costosDe(Convocatoria c, Map<String, BigDecimal> mensuales) {
        if (c.getModalidad() == Modalidad.COIL) {
            BigDecimal cero = BigDecimal.ZERO;
            return DesgloseCostos.calcular(cero, cero, cero, cero, cero, cero, c.getDuracionMeses());
        }
        return CostoService.desglose(c.getConvenio().getUniversidad(), mensuales, c.getDuracionMeses());
    }

    private static List<String> distintos(List<ConvocatoriaResponse> lista,
            Function<ConvocatoriaResponse, String> campo) {
        return lista.stream().map(campo).distinct().sorted().toList();
    }
}
