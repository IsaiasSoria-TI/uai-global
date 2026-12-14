package pe.edu.uai.global.postulacion;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PostulacionRepository extends JpaRepository<Postulacion, Long> {

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "convocatoria")
    java.util.List<Postulacion> findByUsuarioId(Long usuarioId);
}
