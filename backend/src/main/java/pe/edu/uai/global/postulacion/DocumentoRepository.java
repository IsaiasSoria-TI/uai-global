package pe.edu.uai.global.postulacion;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentoRepository extends JpaRepository<Documento, Long> {

    List<Documento> findByPostulacionIdInOrderBySubidoEn(Collection<Long> postulacionIds);

    Optional<Documento> findByIdAndPostulacionId(Long id, Long postulacionId);

    long countByPostulacionId(Long postulacionId);
}
