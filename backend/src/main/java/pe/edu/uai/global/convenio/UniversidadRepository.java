package pe.edu.uai.global.convenio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UniversidadRepository extends JpaRepository<Universidad, Long> {

    Optional<Universidad> findByNombreIgnoreCaseAndPaisIgnoreCase(String nombre, String pais);
}
