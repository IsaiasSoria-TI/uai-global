package pe.edu.uai.global.convocatoria;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.almacen.AlmacenArchivos;
import pe.edu.uai.global.common.catalogo.Carrera;
import pe.edu.uai.global.common.catalogo.CarreraRepository;
import pe.edu.uai.global.common.error.DatoInvalidoException;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;
import pe.edu.uai.global.common.error.ReglaNegocioException;
import pe.edu.uai.global.convenio.Convenio;
import pe.edu.uai.global.convenio.ConvenioRepository;
import pe.edu.uai.global.convocatoria.dto.ConvocatoriaAdminResponse;
import pe.edu.uai.global.convocatoria.dto.ConvocatoriaRequest;
import pe.edu.uai.global.formato.Formato;
import pe.edu.uai.global.formato.FormatoRepository;
import pe.edu.uai.global.postulacion.EstadoPostulacion;
import pe.edu.uai.global.postulacion.PostulacionRepository;

@Service
@RequiredArgsConstructor
public class AdminConvocatoriaService {

    private final ConvocatoriaRepository repository;
    private final ConvenioRepository convenios;
    private final CarreraRepository carreras;
    private final PostulacionRepository postulaciones;
    private final FormatoRepository formatos;
    private final AlmacenArchivos almacen;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<ConvocatoriaAdminResponse> listar() {
        List<Convocatoria> todas = repository.findByEstadoIn(List.of(EstadoConvocatoria.values()));
        Map<Long, Long> totales = PostulacionRepository.porConvocatoria(postulaciones.contar(
                todas.stream().map(Convocatoria::getId).toList(), List.of(EstadoPostulacion.values())));
        return todas.stream()
                .sorted(Comparator.comparing(Convocatoria::getId).reversed())
                .map(c -> aRespuesta(c, totales.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    @Transactional
    public ConvocatoriaAdminResponse crear(ConvocatoriaRequest datos) {
        Convocatoria c = new Convocatoria();
        c.setEstado(EstadoConvocatoria.BORRADOR);
        aplicar(c, datos);
        return aRespuesta(repository.save(c));
    }

    @Transactional
    public ConvocatoriaAdminResponse actualizar(Long id, ConvocatoriaRequest datos) {
        Convocatoria c = buscar(id);
        long aceptadas = postulaciones.countByConvocatoriaIdAndEstado(id, EstadoPostulacion.ACEPTADA);
        if (datos.vacantes() < aceptadas) {
            throw new ReglaNegocioException("Ya hay " + aceptadas + " postulaciones aceptadas: no puede tener menos vacantes");
        }
        aplicar(c, datos);
        if (c.getEstado() == EstadoConvocatoria.PUBLICADA && c.getCarreras().isEmpty()) {
            throw new DatoInvalidoException("Una convocatoria publicada necesita al menos una carrera");
        }
        return aRespuesta(c);
    }

    @Transactional
    public ConvocatoriaAdminResponse publicar(Long id) {
        Convocatoria c = buscar(id);
        if (c.getEstado() == EstadoConvocatoria.PUBLICADA) {
            throw new ReglaNegocioException("La convocatoria ya está publicada");
        }
        if (c.getCarreras().isEmpty()) {
            throw new ReglaNegocioException("Asigne al menos una carrera antes de publicar");
        }
        if (c.getFechaCierrePostulacion().isBefore(LocalDate.now(clock))) {
            throw new ReglaNegocioException("La fecha de cierre ya pasó: actualícela antes de publicar");
        }
        if (!c.getConvenio().isActivo()) {
            throw new ReglaNegocioException("El convenio está inactivo");
        }
        c.setEstado(EstadoConvocatoria.PUBLICADA);
        if (c.getPublicadoEn() == null) {
            c.setPublicadoEn(clock.instant());
        }
        return aRespuesta(c);
    }

    @Transactional
    public ConvocatoriaAdminResponse cerrar(Long id) {
        Convocatoria c = buscar(id);
        if (c.getEstado() != EstadoConvocatoria.PUBLICADA) {
            throw new ReglaNegocioException("Solo se puede cerrar una convocatoria publicada");
        }
        c.setEstado(EstadoConvocatoria.CERRADA);
        return aRespuesta(c);
    }

    /** La copia nace en borrador, sin postulaciones ni formatos. */
    @Transactional
    public ConvocatoriaAdminResponse duplicar(Long id) {
        Convocatoria original = buscar(id);
        Convocatoria copia = new Convocatoria();
        String titulo = original.getTitulo() + " (copia)";
        copia.setTitulo(titulo.length() > 150 ? titulo.substring(0, 150) : titulo);
        copia.setEstado(EstadoConvocatoria.BORRADOR);
        copia.setConvenio(original.getConvenio());
        copia.setDescripcion(original.getDescripcion());
        copia.setPeriodo(original.getPeriodo());
        copia.setVacantes(original.getVacantes());
        copia.setFechaInicioPostulacion(original.getFechaInicioPostulacion());
        copia.setFechaCierrePostulacion(original.getFechaCierrePostulacion());
        copia.setCarreras(new LinkedHashSet<>(original.getCarreras()));
        copia.setDuracionMeses(original.getDuracionMeses());
        copia.setNivel(original.getNivel());
        copia.setModalidad(original.getModalidad());
        copia.setDobleTitulacion(original.isDobleTitulacion());
        copia.setCicloMinimo(original.getCicloMinimo());
        copia.setIdiomaRequerido(original.getIdiomaRequerido());
        copia.setRequisitosAcademicos(original.getRequisitosAcademicos());
        copia.setRutaConvalidacion(original.getRutaConvalidacion());
        return aRespuesta(repository.save(copia));
    }

    @Transactional
    public void eliminar(Long id) {
        Convocatoria c = buscar(id);
        if (c.getEstado() != EstadoConvocatoria.BORRADOR) {
            throw new ReglaNegocioException("Solo se pueden eliminar borradores");
        }
        if (postulaciones.countByConvocatoriaId(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar: tiene postulaciones");
        }
        List<Formato> adjuntos = formatos.findByConvocatoriaIdInOrderByNombre(List.of(id));
        formatos.deleteAll(adjuntos);
        repository.delete(c);
        adjuntos.stream().map(Formato::getRutaAlmacenamiento).filter(r -> r != null).forEach(almacen::borrar);
    }

    private void aplicar(Convocatoria c, ConvocatoriaRequest d) {
        if (d.fechaCierrePostulacion().isBefore(d.fechaInicioPostulacion())) {
            throw new DatoInvalidoException("El cierre no puede ser anterior a la apertura");
        }
        Convenio convenio = convenios.findById(d.convenioId())
                .orElseThrow(() -> new DatoInvalidoException("El convenio no existe"));
        List<Carrera> elegidas = carreras.findAllById(d.carreraIds());
        if (elegidas.size() != d.carreraIds().size()) {
            throw new DatoInvalidoException("Alguna carrera no existe");
        }
        c.setConvenio(convenio);
        c.setTitulo(d.titulo().strip());
        c.setDescripcion(d.descripcion().strip());
        c.setPeriodo(d.periodo().strip());
        c.setVacantes(d.vacantes());
        c.setFechaInicioPostulacion(d.fechaInicioPostulacion());
        c.setFechaCierrePostulacion(d.fechaCierrePostulacion());
        c.setCarreras(new LinkedHashSet<>(elegidas));
        c.setDuracionMeses(d.duracionMeses());
        c.setNivel(d.nivel());
        c.setModalidad(d.modalidad());
        c.setDobleTitulacion(d.dobleTitulacion());
        c.setCicloMinimo(d.cicloMinimo());
        c.setIdiomaRequerido(opcional(d.idiomaRequerido()));
        c.setRequisitosAcademicos(opcional(d.requisitosAcademicos()));
        c.setRutaConvalidacion(opcional(d.rutaConvalidacion()));
    }

    private static String opcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }

    private Convocatoria buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Convocatoria no encontrada"));
    }

    private ConvocatoriaAdminResponse aRespuesta(Convocatoria c) {
        return aRespuesta(c, c.getId() == null ? 0 : postulaciones.countByConvocatoriaId(c.getId()));
    }

    private ConvocatoriaAdminResponse aRespuesta(Convocatoria c, long totalPostulaciones) {
        var universidad = c.getConvenio().getUniversidad();
        Set<Carrera> suyas = c.getCarreras();
        return new ConvocatoriaAdminResponse(c.getId(), c.getConvenio().getId(), c.getTitulo(), c.getDescripcion(),
                c.getPeriodo(), c.getVacantes(), c.getFechaInicioPostulacion(), c.getFechaCierrePostulacion(),
                c.getEstado(), c.estadoVisible(LocalDate.now(clock)), universidad.getNombre(), universidad.getPais(),
                universidad.getImagenUrl(), Alcance.de(universidad.getPais()),
                suyas.stream().map(Carrera::getId).sorted().toList(), c.getDuracionMeses(), c.getNivel(),
                c.getModalidad(), c.isDobleTitulacion(), c.getCicloMinimo(), c.getIdiomaRequerido(),
                c.getRequisitosAcademicos(), c.getRutaConvalidacion(),
                totalPostulaciones);
    }
}
