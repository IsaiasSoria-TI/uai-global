package pe.edu.uai.global.postulacion;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostulacionRepository extends JpaRepository<Postulacion, Long> {

    @EntityGraph(attributePaths = "convocatoria.convenio.universidad")
    List<Postulacion> findByUsuarioId(Long usuarioId);

    Optional<Postulacion> findByIdAndUsuarioId(Long id, Long usuarioId);

    Optional<Postulacion> findByUsuarioIdAndConvocatoriaId(Long usuarioId, Long convocatoriaId);

    @EntityGraph(attributePaths = { "convocatoria.convenio.universidad", "usuario.carrera", "usuario.sede" })
    List<Postulacion> findByEstadoNotOrderByActualizadoEnDesc(EstadoPostulacion estado);

    long countByConvocatoriaIdAndEstado(Long convocatoriaId, EstadoPostulacion estado);

    long countByConvocatoriaId(Long convocatoriaId);
}
