package pe.edu.uai.global.postulacion;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.almacen.AlmacenArchivos;
import pe.edu.uai.global.almacen.ArchivoPdf;
import pe.edu.uai.global.auth.Usuario;
import pe.edu.uai.global.auth.UsuarioRepository;
import pe.edu.uai.global.common.error.DatoInvalidoException;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;
import pe.edu.uai.global.common.error.ReglaNegocioException;
import pe.edu.uai.global.convocatoria.Convocatoria;
import pe.edu.uai.global.convocatoria.ConvocatoriaRepository;
import pe.edu.uai.global.convocatoria.EstadoConvocatoria;
import pe.edu.uai.global.convocatoria.EstadoVisible;
import pe.edu.uai.global.formato.FormatoRepository;
import pe.edu.uai.global.formato.FormatoResponse;
import pe.edu.uai.global.postulacion.dto.DocumentoResponse;
import pe.edu.uai.global.postulacion.dto.ElegibilidadResponse;
import pe.edu.uai.global.postulacion.dto.PostulacionResponse;

/** Operaciones del estudiante: siempre sobre sus propias postulaciones. */
@Service
@RequiredArgsConstructor
public class PostulacionService {

    public static final List<String> TIPOS = List.of("Formato de postulación", "Certificado de notas",
            "Carta de motivación", "DNI o pasaporte", "Otro");
    private static final int MAXIMO_DOCUMENTOS = 10;

    private final PostulacionRepository repository;
    private final DocumentoRepository documentos;
    private final ConvocatoriaRepository convocatorias;
    private final FormatoRepository formatos;
    private final UsuarioRepository usuarios;
    private final AlmacenArchivos almacen;
    private final Clock clock;

    @Transactional(readOnly = true)
    public ElegibilidadResponse elegibilidad(String email, Long convocatoriaId) {
        Usuario usuario = usuario(email);
        Convocatoria convocatoria = publicada(convocatoriaId);
        Long existente = repository.findByUsuarioIdAndConvocatoriaId(usuario.getId(), convocatoriaId)
                .map(Postulacion::getId).orElse(null);
        String motivo = existente != null ? "Ya postuló a esta convocatoria." : impedimento(usuario, convocatoria);
        return new ElegibilidadResponse(motivo == null, motivo, existente);
    }

    @Transactional
    public PostulacionResponse postular(String email, Long convocatoriaId) {
        Usuario usuario = usuario(email);
        Convocatoria convocatoria = publicada(convocatoriaId);
        if (repository.findByUsuarioIdAndConvocatoriaId(usuario.getId(), convocatoriaId).isPresent()) {
            throw new ReglaNegocioException("Ya postuló a esta convocatoria.");
        }
        String motivo = impedimento(usuario, convocatoria);
        if (motivo != null) {
            throw new ReglaNegocioException(motivo);
        }
        Postulacion postulacion = new Postulacion();
        postulacion.setUsuario(usuario);
        postulacion.setConvocatoria(convocatoria);
        postulacion.setEstado(EstadoPostulacion.BORRADOR);
        return aRespuestas(List.of(repository.saveAndFlush(postulacion))).getFirst();
    }

    @Transactional(readOnly = true)
    public List<PostulacionResponse> mias(String email) {
        return aRespuestas(repository.findByUsuarioId(usuario(email).getId()));
    }

    @Transactional
    public DocumentoResponse subir(String email, Long postulacionId, String tipo, MultipartFile archivo) {
        Postulacion postulacion = propia(email, postulacionId);
        comprobarEditable(postulacion);
        if (!TIPOS.contains(tipo)) {
            throw new DatoInvalidoException("Seleccione el tipo de documento");
        }
        if (documentos.countByPostulacionId(postulacionId) >= MAXIMO_DOCUMENTOS) {
            throw new ReglaNegocioException("Puede adjuntar hasta " + MAXIMO_DOCUMENTOS + " documentos");
        }
        ArchivoPdf pdf = ArchivoPdf.de(archivo);
        Documento documento = new Documento();
        documento.setPostulacion(postulacion);
        documento.setTipo(tipo);
        documento.setNombreArchivo(pdf.nombre());
        documento.setTamanoBytes(pdf.contenido().length);
        documento.setRutaAlmacenamiento("postulaciones/" + postulacionId + "/" + UUID.randomUUID() + ".pdf");
        almacen.guardar(documento.getRutaAlmacenamiento(), pdf.contenido());
        return aDocumento(documentos.saveAndFlush(documento));
    }

    @Transactional
    public void quitar(String email, Long postulacionId, Long documentoId) {
        Postulacion postulacion = propia(email, postulacionId);
        comprobarEditable(postulacion);
        Documento documento = documento(postulacionId, documentoId);
        if (postulacion.getEstado() == EstadoPostulacion.ENVIADA
                && documentos.countByPostulacionId(postulacionId) <= 1) {
            throw new ReglaNegocioException("Una postulación enviada debe conservar al menos un documento");
        }
        documentos.delete(documento);
        almacen.borrar(documento.getRutaAlmacenamiento());
    }

    @Transactional(readOnly = true)
    public ArchivoPdf descargar(String email, Long postulacionId, Long documentoId) {
        propia(email, postulacionId);
        Documento documento = documento(postulacionId, documentoId);
        return new ArchivoPdf(documento.getNombreArchivo(), almacen.leer(documento.getRutaAlmacenamiento()));
    }

    @Transactional
    public PostulacionResponse enviar(String email, Long postulacionId) {
        Postulacion postulacion = propia(email, postulacionId);
        if (postulacion.getEstado() != EstadoPostulacion.BORRADOR) {
            throw new ReglaNegocioException("La postulación ya fue enviada");
        }
        if (postulacion.getConvocatoria().estadoVisible(LocalDate.now(clock)) != EstadoVisible.ABIERTA) {
            throw new ReglaNegocioException("La convocatoria ya no está abierta");
        }
        if (documentos.countByPostulacionId(postulacionId) == 0) {
            throw new ReglaNegocioException("Adjunte al menos un documento antes de enviar");
        }
        postulacion.setEstado(EstadoPostulacion.ENVIADA);
        return aRespuestas(List.of(repository.saveAndFlush(postulacion))).getFirst();
    }

    /** Null si cumple las condiciones para postular. */
    private String impedimento(Usuario usuario, Convocatoria c) {
        if (c.estadoVisible(LocalDate.now(clock)) != EstadoVisible.ABIERTA) {
            return "La convocatoria no está abierta.";
        }
        if (usuario.getCarrera() == null
                || c.getCarreras().stream().noneMatch(x -> x.getId().equals(usuario.getCarrera().getId()))) {
            return "La convocatoria no incluye su carrera.";
        }
        if (usuario.getNivel() == null || usuario.getCiclo() == null) {
            return "Su nivel o ciclo no están registrados. Contacte a la oficina de convenios.";
        }
        if (usuario.getNivel() != c.getNivel()) {
            return "La convocatoria es para otro nivel de estudios.";
        }
        if (usuario.getCiclo() < c.cicloMinimoEfectivo()) {
            return "Se requiere estar en el ciclo " + c.cicloMinimoEfectivo() + " o superior.";
        }
        return null;
    }

    private Usuario usuario(String email) {
        return usuarios.buscarPorEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private Convocatoria publicada(Long id) {
        return convocatorias.findById(id)
                .filter(c -> c.getEstado() != EstadoConvocatoria.BORRADOR)
                .orElseThrow(() -> new RecursoNoEncontradoException("Convocatoria no encontrada"));
    }

    /** Una postulación ajena responde igual que una inexistente. */
    private Postulacion propia(String email, Long id) {
        return repository.findByIdAndUsuarioId(id, usuario(email).getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Postulación no encontrada"));
    }

    private Documento documento(Long postulacionId, Long documentoId) {
        return documentos.findByIdAndPostulacionId(documentoId, postulacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Documento no encontrado"));
    }

    private static void comprobarEditable(Postulacion p) {
        if (!editable(p)) {
            throw new ReglaNegocioException("La postulación ya está en evaluación y no admite cambios");
        }
    }

    private static boolean editable(Postulacion p) {
        return p.getEstado() == EstadoPostulacion.BORRADOR || p.getEstado() == EstadoPostulacion.ENVIADA;
    }

    static DocumentoResponse aDocumento(Documento d) {
        return new DocumentoResponse(d.getId(), d.getTipo(), d.getNombreArchivo(), d.getTamanoBytes(),
                d.getSubidoEn());
    }

    private List<PostulacionResponse> aRespuestas(List<Postulacion> lista) {
        Map<Long, List<DocumentoResponse>> adjuntos = documentos
                .findByPostulacionIdInOrderBySubidoEn(lista.stream().map(Postulacion::getId).toList()).stream()
                .collect(Collectors.groupingBy(d -> d.getPostulacion().getId(),
                        Collectors.mapping(PostulacionService::aDocumento, Collectors.toList())));
        Map<Long, List<FormatoResponse>> descargables = formatos
                .findByConvocatoriaIdInOrderByNombre(lista.stream().map(p -> p.getConvocatoria().getId()).toList())
                .stream().map(FormatoResponse::de)
                .collect(Collectors.groupingBy(FormatoResponse::convocatoriaId));
        return lista.stream().map(p -> {
            Convocatoria c = p.getConvocatoria();
            return new PostulacionResponse(p.getId(), c.getId(), c.getTitulo(),
                    c.getConvenio().getUniversidad().getNombre(), c.getPeriodo(), p.getEstado(),
                    p.getObservacion(), p.getActualizadoEn(), editable(p),
                    adjuntos.getOrDefault(p.getId(), List.of()), descargables.getOrDefault(c.getId(), List.of()));
        }).toList();
    }
}
