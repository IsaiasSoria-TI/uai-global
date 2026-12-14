package pe.edu.uai.global.convocatoria;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConvocatoriaRepository extends JpaRepository<Convocatoria, Long> {

    @EntityGraph(attributePaths = { "convenio.universidad", "carreras" })
    List<Convocatoria> findByEstadoIn(Collection<EstadoConvocatoria> estados);

    @EntityGraph(attributePaths = { "convenio.universidad", "carreras" })
    Optional<Convocatoria> findByIdAndEstadoIn(Long id, Collection<EstadoConvocatoria> estados);
}
