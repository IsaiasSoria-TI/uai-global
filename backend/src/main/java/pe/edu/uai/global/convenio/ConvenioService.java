package pe.edu.uai.global.convenio;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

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

    static final int MAXIMO_IMAGEN = 2 * 1024 * 1024;
    private static final String RUTA_IMAGEN = "/api/imagenes/universidades/";

    private final ConvenioRepository repository;
    private final UniversidadRepository universidades;
    private final CostoDestinoRepository costosDestino;
    private final CostoService costos;
    private final ImagenUniversidadRepository imagenes;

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
        return guardar(buscar(id), datos);
    }

    /** La imagen es de la universidad: la comparten todos sus convenios. */
    @Transactional
    public void subirImagen(Long id, MultipartFile archivo) {
        Universidad universidad = buscar(id).getUniversidad();
        imagenes.save(new ImagenUniversidad(universidad.getId(), jpeg(archivo)));
        universidad.setImagenUrl(RUTA_IMAGEN + universidad.getId() + "?v=" + System.currentTimeMillis());
    }

    @Transactional(readOnly = true)
    public byte[] imagen(Long universidadId) {
        return imagenes.findById(universidadId).map(ImagenUniversidad::getContenido)
                .orElseThrow(() -> new RecursoNoEncontradoException("Imagen no encontrada"));
    }

    private Convenio buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Convenio no encontrado"));
    }

    /** Se valida por su contenido, no por la extensión ni por el tipo que declare el navegador. */
    private static byte[] jpeg(MultipartFile archivo) {
        if (archivo.getSize() > MAXIMO_IMAGEN) {
            throw new DatoInvalidoException("La imagen supera los 2 MB");
        }
        try {
            byte[] bytes = archivo.getBytes();
            if (bytes.length < 4 || bytes[0] != (byte) 0xFF || bytes[1] != (byte) 0xD8 || bytes[2] != (byte) 0xFF) {
                throw new DatoInvalidoException("La imagen debe ser JPEG");
            }
            return bytes;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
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
        if (u.getImagenUrl() == null || !u.getImagenUrl().startsWith(RUTA_IMAGEN)) {
            imagenes.deleteById(u.getId());
        }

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
