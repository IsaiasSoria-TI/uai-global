package pe.edu.uai.global.auth;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @Query("select u from Usuario u join fetch u.rol where u.email = :email")
    Optional<Usuario> buscarPorEmail(@Param("email") String email);

    boolean existsByCarreraId(Long carreraId);

    long countByRolNombreAndActivoTrue(RolNombre nombre);
}
