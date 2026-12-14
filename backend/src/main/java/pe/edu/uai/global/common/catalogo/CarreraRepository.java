package pe.edu.uai.global.common.catalogo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CarreraRepository extends JpaRepository<Carrera, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    @Query("select count(c) from Convocatoria c join c.carreras k where k.id = :id")
    long contarConvocatorias(@Param("id") Long id);

    @Query("select u.carrera.id from Usuario u where u.carrera is not null "
            + "union select k.id from Convocatoria c join c.carreras k")
    List<Long> idsEnUso();
}
