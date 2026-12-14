package pe.edu.uai.global.auth;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, Long> {

    java.util.Optional<Rol> findByNombre(RolNombre nombre);
}
