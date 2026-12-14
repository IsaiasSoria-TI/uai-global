package pe.edu.uai.global.convocatoria;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConvocatoriaRepository extends JpaRepository<Convocatoria, Long> {

    @EntityGraph(attributePaths = { "convenio.universidad", "carreras" })
    List<Convocatoria> findByEstadoAndFechaCierrePostulacionGreaterThanEqualOrderByFechaCierrePostulacionAsc(
            EstadoConvocatoria estado, LocalDate desde);
}
