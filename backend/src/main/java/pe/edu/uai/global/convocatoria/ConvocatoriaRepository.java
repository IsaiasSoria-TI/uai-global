package pe.edu.uai.global.convocatoria;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConvocatoriaRepository extends JpaRepository<Convocatoria, Long> {

    /** Bloquea la fila para que dos aceptaciones simultáneas no superen las vacantes. */
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select c from Convocatoria c where c.id = :id")
    Optional<Convocatoria> bloquear(@org.springframework.data.repository.query.Param("id") Long id);

    @EntityGraph(attributePaths = { "convenio.universidad", "carreras" })
    List<Convocatoria> findByEstadoIn(Collection<EstadoConvocatoria> estados);

    @EntityGraph(attributePaths = { "convenio.universidad", "carreras" })
    Optional<Convocatoria> findByIdAndEstadoIn(Long id, Collection<EstadoConvocatoria> estados);
}
