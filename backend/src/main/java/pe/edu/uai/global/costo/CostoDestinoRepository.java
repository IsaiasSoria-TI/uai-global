package pe.edu.uai.global.costo;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CostoDestinoRepository extends JpaRepository<CostoDestino, Long> {

    List<CostoDestino> findByUniversidadIdIn(Collection<Long> universidadIds);

    List<CostoDestino> findByUniversidadId(Long universidadId);
}
