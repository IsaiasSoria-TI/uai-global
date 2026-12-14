package pe.edu.uai.global.convenio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.common.error.DatoInvalidoException;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;
import pe.edu.uai.global.common.error.ReglaNegocioException;
import pe.edu.uai.global.convenio.dto.ConvenioRequest;
import pe.edu.uai.global.convenio.dto.ConvenioResponse;
import pe.edu.uai.global.costo.CostoDestino;
import pe.edu.uai.global.costo.CostoDestinoRepository;
import pe.edu.uai.global.costo.CostoService;

@Service
@RequiredArgsConstructor
public class ConvenioService {

    private final ConvenioRepository repository;
    private final UniversidadRepository universidades;
    private final CostoDestinoRepository costosDestino;
    private final CostoService costos;

    @Transactional(readOnly = true)
    public List<ConvenioResponse> listar() {
        List<Convenio> todos = repository.findAllByOrderByCodigo();
        var mensuales = costos.mensuales(todos.stream().map(c -> c.getUniversidad().getId()).distinct().toList());
        return todos.stream()
                .map(c -> aRespuesta(c, mensuales.getOrDefault(c.getUniversidad().getId(), Map.of())))
                .toList();
    }

    /** Si la universidad ya existe (mismo nombre y país) se reutiliza y se actualizan sus datos. */
    @Transactional
    public ConvenioResponse crear(ConvenioRequest datos) {
        Universidad universidad = universidades
                .findByNombreIgnoreCaseAndPaisIgnoreCase(datos.universidad().strip(), datos.pais().strip())
                .orElseGet(Universidad::new);
        Convenio convenio = new Convenio();
        convenio.setUniversidad(universidad);
        return guardar(convenio, datos);
    }

    @Transactional
    public ConvenioResponse actualizar(Long id, ConvenioRequest datos) {
        Convenio convenio = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Convenio no encontrado"));
        return guardar(convenio, datos);
    }

    private ConvenioResponse guardar(Convenio c, ConvenioRequest d) {
        if (d.fechaFin().isBefore(d.fechaInicio())) {
            throw new DatoInvalidoException("La fecha de fin no puede ser anterior a la de inicio");
        }
        String codigo = d.codigo().strip();
        if (repository.existsByCodigoIgnoreCaseAndIdNot(codigo, c.getId() == null ? 0L : c.getId())) {
            throw new ReglaNegocioException("Ya existe un convenio con ese código");
        }
        Universidad u = c.getUniversidad();
        u.setNombre(d.universidad().strip());
        u.setPais(d.pais().strip());
        u.setCiudad(d.ciudad().strip());
        u.setSitioWeb(opcional(d.sitioWeb()));
        u.setImagenUrl(opcional(d.imagenUrl()));
        u.setClima(opcional(d.clima()));
        u.setCostoPasaje(d.costoPasaje());
        u.setCostoVisa(d.costoVisa());
        u.setCostoSeguro(d.costoSeguro());
        universidades.save(u);

        c.setCodigo(codigo);
        c.setFechaInicio(d.fechaInicio());
        c.setFechaFin(d.fechaFin());
        c.setActivo(d.activo());
        c.setCategoriaBeneficio(d.categoriaBeneficio().strip());
        c.setDescripcionBeneficio(opcional(d.descripcionBeneficio()));
        c.setCondicionesViaje(opcional(d.condicionesViaje()));
        repository.save(c);

        Map<String, BigDecimal> montos = Map.of(CostoService.ALOJAMIENTO, d.alojamiento(),
                CostoService.ALIMENTACION, d.alimentacion(), CostoService.TRANSPORTE, d.transporte());
        guardarCostos(u, montos);
        return aRespuesta(c, montos);
    }

    private void guardarCostos(Universidad universidad, Map<String, BigDecimal> montos) {
        List<CostoDestino> actuales = costosDestino.findByUniversidadId(universidad.getId());
        montos.forEach((concepto, monto) -> {
            CostoDestino costo = actuales.stream().filter(x -> x.getConcepto().equals(concepto)).findFirst()
                    .orElseGet(CostoDestino::new);
            costo.setUniversidad(universidad);
            costo.setConcepto(concepto);
            costo.setMontoMensual(monto);
            costo.setMoneda("PEN");
            costosDestino.save(costo);
        });
    }

    private static String opcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }

    private static ConvenioResponse aRespuesta(Convenio c, Map<String, BigDecimal> mensuales) {
        Universidad u = c.getUniversidad();
        return new ConvenioResponse(c.getId(), c.getCodigo(), c.getFechaInicio(), c.getFechaFin(), c.isActivo(),
                c.getCategoriaBeneficio(), c.getDescripcionBeneficio(), c.getCondicionesViaje(), u.getNombre(),
                u.getPais(), u.getCiudad(), u.getSitioWeb(), u.getImagenUrl(), u.getClima(), u.getCostoPasaje(),
                u.getCostoVisa(), u.getCostoSeguro(),
                mensuales.getOrDefault(CostoService.ALOJAMIENTO, BigDecimal.ZERO),
                mensuales.getOrDefault(CostoService.ALIMENTACION, BigDecimal.ZERO),
                mensuales.getOrDefault(CostoService.TRANSPORTE, BigDecimal.ZERO));
    }
}
