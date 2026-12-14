package pe.edu.uai.global.postulacion;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostulacionRepository extends JpaRepository<Postulacion, Long> {

    @EntityGraph(attributePaths = "convocatoria.convenio.universidad")
    List<Postulacion> findByUsuarioId(Long usuarioId);

    Optional<Postulacion> findByIdAndUsuarioId(Long id, Long usuarioId);

    Optional<Postulacion> findByUsuarioIdAndConvocatoriaId(Long usuarioId, Long convocatoriaId);

    @EntityGraph(attributePaths = { "convocatoria.convenio.universidad", "usuario.carrera", "usuario.sede" })
    List<Postulacion> findByEstadoNotOrderByActualizadoEnDesc(EstadoPostulacion estado);

    long countByConvocatoriaIdAndEstado(Long convocatoriaId, EstadoPostulacion estado);

    long countByConvocatoriaId(Long convocatoriaId);

    /** Cuenta por convocatoria en una sola consulta: los listados no repiten una por fila. */
    @Query("""
            select p.convocatoria.id as convocatoriaId, count(p) as total from Postulacion p
            where p.convocatoria.id in :ids and p.estado in :estados group by p.convocatoria.id""")
    List<Conteo> contar(@Param("ids") Collection<Long> ids, @Param("estados") Collection<EstadoPostulacion> estados);

    interface Conteo {
        Long getConvocatoriaId();

        Long getTotal();
    }

    static Map<Long, Long> porConvocatoria(List<Conteo> conteos) {
        return conteos.stream().collect(Collectors.toMap(Conteo::getConvocatoriaId, Conteo::getTotal));
    }
}
