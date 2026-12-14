package pe.edu.uai.global.costo;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.convenio.UniversidadRepository;
import pe.edu.uai.global.costo.dto.DestinoCosto;

@Service
@RequiredArgsConstructor
public class DestinoCostoService {

    /** Duración propuesta cuando se calcula sin una convocatoria. */
    private static final int MESES_POR_DEFECTO = 5;

    private final UniversidadRepository universidades;
    private final CostoService costos;

    @Transactional(readOnly = true)
    public List<DestinoCosto> listar() {
        var todas = universidades.findAll(Sort.by("pais", "nombre"));
        var mensuales = costos.mensuales(todas.stream().map(u -> u.getId()).toList());
        return todas.stream()
                .map(u -> new DestinoCosto(u.getId(), u.getNombre(), u.getCiudad(), u.getPais(),
                        CostoService.desglose(u, mensuales.getOrDefault(u.getId(), Map.of()), MESES_POR_DEFECTO)))
                .toList();
    }
}
