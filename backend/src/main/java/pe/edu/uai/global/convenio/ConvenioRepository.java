package pe.edu.uai.global.convenio;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConvenioRepository extends JpaRepository<Convenio, Long> {

    @EntityGraph(attributePaths = "universidad")
    List<Convenio> findAllByOrderByCodigo();

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
}
