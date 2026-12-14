package pe.edu.uai.global.convocatoria;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.common.catalogo.Carrera;
import pe.edu.uai.global.convenio.Universidad;
import pe.edu.uai.global.convocatoria.dto.ConvocatoriaResumenResponse;

@Service
@RequiredArgsConstructor
public class ConvocatoriaService {

    private final ConvocatoriaRepository repository;
    private final Clock clock;

    /** Convocatorias publicadas cuyo plazo de postulación aún no ha cerrado. */
    @Transactional(readOnly = true)
    public List<ConvocatoriaResumenResponse> listarVigentes() {
        return repository
                .findByEstadoAndFechaCierrePostulacionGreaterThanEqualOrderByFechaCierrePostulacionAsc(
                        EstadoConvocatoria.PUBLICADA, LocalDate.now(clock))
                .stream()
                .map(ConvocatoriaService::aResumen)
                .toList();
    }

    private static ConvocatoriaResumenResponse aResumen(Convocatoria c) {
        Universidad universidad = c.getConvenio().getUniversidad();
        return new ConvocatoriaResumenResponse(
                c.getId(),
                c.getTitulo(),
                c.getDescripcion(),
                c.getPeriodo(),
                universidad.getNombre(),
                universidad.getPais(),
                c.getVacantes(),
                c.getFechaInicioPostulacion(),
                c.getFechaCierrePostulacion(),
                c.getCarreras().stream().map(Carrera::getNombre).sorted().toList());
    }
}
