package pe.edu.uai.global.formato;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FormatoRepository extends JpaRepository<Formato, Long> {

    List<Formato> findByConvocatoriaIdInOrderByNombre(Collection<Long> convocatoriaIds);

    Optional<Formato> findByIdAndConvocatoriaId(Long id, Long convocatoriaId);
}
