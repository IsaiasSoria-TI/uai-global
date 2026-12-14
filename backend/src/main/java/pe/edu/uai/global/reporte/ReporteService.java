package pe.edu.uai.global.reporte;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.auth.RolNombre;
import pe.edu.uai.global.auth.UsuarioRepository;
import pe.edu.uai.global.common.catalogo.CarreraRepository;
import pe.edu.uai.global.convocatoria.Alcance;
import pe.edu.uai.global.convocatoria.Convocatoria;
import pe.edu.uai.global.convocatoria.ConvocatoriaRepository;
import pe.edu.uai.global.convocatoria.EstadoConvocatoria;
import pe.edu.uai.global.convocatoria.EstadoVisible;
import pe.edu.uai.global.reporte.dto.Indicadores;
import pe.edu.uai.global.reporte.dto.ReporteResponse;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ReporteRepository repository;
    private final ConvocatoriaRepository convocatorias;
    private final CarreraRepository carreras;
    private final UsuarioRepository usuarios;
    private final Clock clock;

    @Transactional(readOnly = true)
    public Indicadores indicadores() {
        LocalDate hoy = LocalDate.now(clock);
        List<Convocatoria> todas = convocatorias.findByEstadoIn(List.of(EstadoConvocatoria.values()));
        long abiertas = todas.stream()
                .filter(c -> c.getEstado() == EstadoConvocatoria.PUBLICADA && c.estadoVisible(hoy) == EstadoVisible.ABIERTA)
                .count();
        long internacionales = todas.stream()
                .filter(c -> Alcance.de(c.getConvenio().getUniversidad().getPais()) == Alcance.INTERNACIONAL)
                .count();
        return new Indicadores(todas.size(), abiertas, internacionales, carreras.count());
    }

    @Transactional(readOnly = true)
    public ReporteResponse reporte() {
        long estudiantes = usuarios.countByRolNombreAndActivoTrue(RolNombre.ESTUDIANTE);
        long postulantes = repository.postulantes();
        double tasa = estudiantes == 0 ? 0 : Math.round(postulantes * 1000.0 / estudiantes) / 10.0;
        return new ReporteResponse(repository.porSede(), repository.porCarrera(), repository.porPais(),
                repository.porEstado(), estudiantes, postulantes, tasa);
    }
}
