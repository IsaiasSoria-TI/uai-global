package pe.edu.uai.global.postulacion;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.almacen.AlmacenArchivos;
import pe.edu.uai.global.almacen.ArchivoPdf;
import pe.edu.uai.global.common.error.DatoInvalidoException;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;
import pe.edu.uai.global.common.error.ReglaNegocioException;
import pe.edu.uai.global.convocatoria.Convocatoria;
import pe.edu.uai.global.convocatoria.ConvocatoriaRepository;
import pe.edu.uai.global.postulacion.dto.CambiarEstadoRequest;
import pe.edu.uai.global.postulacion.dto.DocumentoResponse;
import pe.edu.uai.global.postulacion.dto.PostulacionAdminResponse;

/** Revisión por la oficina de convenios. Los borradores del estudiante no se muestran. */
@Service
@RequiredArgsConstructor
public class RevisionService {

    private final PostulacionRepository repository;
    private final DocumentoRepository documentos;
    private final ConvocatoriaRepository convocatorias;
    private final AlmacenArchivos almacen;

    @Transactional(readOnly = true)
    public List<PostulacionAdminResponse> listar() {
        return aRespuestas(repository.findByEstadoNotOrderByActualizadoEnDesc(EstadoPostulacion.BORRADOR));
    }

    @Transactional
    public PostulacionAdminResponse cambiarEstado(Long id, CambiarEstadoRequest request) {
        Postulacion postulacion = enviada(id);
        EstadoPostulacion nuevo = request.estado();
        if (nuevo == EstadoPostulacion.BORRADOR || nuevo == EstadoPostulacion.ENVIADA) {
            throw new DatoInvalidoException("Ese estado no se puede asignar");
        }
        String observacion = request.observacion() == null ? "" : request.observacion().strip();
        if (nuevo == EstadoPostulacion.RECHAZADA && observacion.isEmpty()) {
            throw new DatoInvalidoException("Explique el motivo del rechazo en la observación");
        }
        if (nuevo == EstadoPostulacion.ACEPTADA && postulacion.getEstado() != EstadoPostulacion.ACEPTADA) {
            Long convocatoriaId = postulacion.getConvocatoria().getId();
            Convocatoria convocatoria = convocatorias.bloquear(convocatoriaId).orElseThrow();
            if (repository.countByConvocatoriaIdAndEstado(convocatoriaId, EstadoPostulacion.ACEPTADA)
                    >= convocatoria.getVacantes()) {
                throw new ReglaNegocioException("No quedan vacantes en esta convocatoria");
            }
        }
        postulacion.setEstado(nuevo);
        postulacion.setObservacion(observacion.isEmpty() ? null : observacion);
        return aRespuestas(List.of(repository.saveAndFlush(postulacion))).getFirst();
    }

    @Transactional(readOnly = true)
    public ArchivoPdf descargar(Long postulacionId, Long documentoId) {
        enviada(postulacionId);
        Documento documento = documentos.findByIdAndPostulacionId(documentoId, postulacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Documento no encontrado"));
        return new ArchivoPdf(documento.getNombreArchivo(), almacen.leer(documento.getRutaAlmacenamiento()));
    }

    private Postulacion enviada(Long id) {
        return repository.findById(id)
                .filter(p -> p.getEstado() != EstadoPostulacion.BORRADOR)
                .orElseThrow(() -> new RecursoNoEncontradoException("Postulación no encontrada"));
    }

    private List<PostulacionAdminResponse> aRespuestas(List<Postulacion> lista) {
        Map<Long, List<DocumentoResponse>> adjuntos = documentos
                .findByPostulacionIdInOrderBySubidoEn(lista.stream().map(Postulacion::getId).toList()).stream()
                .collect(Collectors.groupingBy(d -> d.getPostulacion().getId(),
                        Collectors.mapping(PostulacionService::aDocumento, Collectors.toList())));
        Map<Long, Long> aceptadas = lista.stream().map(p -> p.getConvocatoria().getId()).distinct()
                .collect(Collectors.toMap(c -> c,
                        c -> repository.countByConvocatoriaIdAndEstado(c, EstadoPostulacion.ACEPTADA)));
        return lista.stream().map(p -> {
            var u = p.getUsuario();
            var c = p.getConvocatoria();
            return new PostulacionAdminResponse(p.getId(), c.getId(), c.getTitulo(),
                    c.getConvenio().getUniversidad().getNombre(), u.getNombres() + " " + u.getApellidos(),
                    u.getEmail(), u.getCarrera() == null ? null : u.getCarrera().getNombre(),
                    u.getSede() == null ? null : u.getSede().getNombre(), p.getEstado(), p.getObservacion(),
                    p.getActualizadoEn(), c.getVacantes(), aceptadas.get(c.getId()),
                    adjuntos.getOrDefault(p.getId(), List.of()));
        }).toList();
    }
}
