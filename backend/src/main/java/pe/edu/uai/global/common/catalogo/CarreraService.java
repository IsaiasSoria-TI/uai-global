package pe.edu.uai.global.common.catalogo;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.auth.UsuarioRepository;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;
import pe.edu.uai.global.common.error.ReglaNegocioException;

@Service
@RequiredArgsConstructor
public class CarreraService {

    private final CarreraRepository repository;
    private final UsuarioRepository usuarios;

    @Transactional(readOnly = true)
    public List<CarreraResponse> listar() {
        Set<Long> enUso = new HashSet<>(repository.idsEnUso());
        return repository.findAll(Sort.by("nombre")).stream()
                .map(c -> new CarreraResponse(c.getId(), c.getNombre(), enUso.contains(c.getId())))
                .toList();
    }

    @Transactional
    public CarreraResponse agregar(String nombre) {
        String limpio = nombre.strip().replaceAll("\\s+", " ");
        if (repository.existsByNombreIgnoreCase(limpio)) {
            throw new ReglaNegocioException("Esa carrera ya existe");
        }
        Carrera carrera = new Carrera();
        carrera.setNombre(limpio);
        repository.save(carrera);
        return new CarreraResponse(carrera.getId(), carrera.getNombre(), false);
    }

    @Transactional
    public void eliminar(Long id) {
        Carrera carrera = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Carrera no encontrada"));
        if (usuarios.existsByCarreraId(id) || repository.contarConvocatorias(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar: la carrera está en uso");
        }
        repository.delete(carrera);
    }
}
