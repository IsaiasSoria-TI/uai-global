package pe.edu.uai.global.formato;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.almacen.AlmacenArchivos;
import pe.edu.uai.global.almacen.ArchivoPdf;
import pe.edu.uai.global.common.error.DatoInvalidoException;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;
import pe.edu.uai.global.convocatoria.Convocatoria;
import pe.edu.uai.global.convocatoria.ConvocatoriaRepository;
import pe.edu.uai.global.convocatoria.EstadoConvocatoria;

@Service
@RequiredArgsConstructor
public class FormatoService {

    private final FormatoRepository formatos;
    private final ConvocatoriaRepository convocatorias;
    private final AlmacenArchivos almacen;

    /** Los formatos de un borrador solo los ve el administrador. */
    @Transactional(readOnly = true)
    public List<FormatoResponse> listar(Long convocatoriaId, boolean esAdmin) {
        comprobarVisible(convocatoriaId, esAdmin);
        return formatos.findByConvocatoriaIdInOrderByNombre(List.of(convocatoriaId)).stream()
                .map(FormatoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ArchivoPdf descargar(Long convocatoriaId, Long id, boolean esAdmin) {
        comprobarVisible(convocatoriaId, esAdmin);
        Formato formato = formatos.findByIdAndConvocatoriaId(id, convocatoriaId)
                .filter(f -> f.getRutaAlmacenamiento() != null)
                .orElseThrow(() -> new RecursoNoEncontradoException("Formato no encontrado"));
        return new ArchivoPdf(formato.getNombreArchivo(), almacen.leer(formato.getRutaAlmacenamiento()));
    }

    /** Recibe un PDF o un enlace, no ambos. */
    @Transactional
    public FormatoResponse agregar(Long convocatoriaId, String nombre, String url, MultipartFile archivo) {
        comprobarVisible(convocatoriaId, true);
        if (nombre == null || nombre.isBlank() || nombre.strip().length() > 150) {
            throw new DatoInvalidoException("Indique un nombre de hasta 150 caracteres");
        }
        boolean hayEnlace = url != null && !url.isBlank();
        boolean hayArchivo = archivo != null && !archivo.isEmpty();
        if (hayEnlace == hayArchivo) {
            throw new DatoInvalidoException("Adjunte un PDF o indique un enlace (solo uno de los dos)");
        }
        Formato formato = new Formato();
        formato.setConvocatoriaId(convocatoriaId);
        formato.setNombre(nombre.strip());
        if (hayEnlace) {
            if (url.strip().length() > 500 || !url.strip().matches("(?i)https?://\\S+")) {
                throw new DatoInvalidoException("El enlace debe empezar con http:// o https://");
            }
            formato.setUrl(url.strip());
        } else {
            ArchivoPdf pdf = ArchivoPdf.de(archivo);
            formato.setNombreArchivo(pdf.nombre());
            formato.setRutaAlmacenamiento("formatos/" + convocatoriaId + "/" + UUID.randomUUID() + ".pdf");
            almacen.guardar(formato.getRutaAlmacenamiento(), pdf.contenido());
        }
        return FormatoResponse.de(formatos.save(formato));
    }

    @Transactional
    public void eliminar(Long id) {
        Formato formato = formatos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Formato no encontrado"));
        formatos.delete(formato);
        if (formato.getRutaAlmacenamiento() != null) {
            almacen.borrar(formato.getRutaAlmacenamiento());
        }
    }

    private void comprobarVisible(Long convocatoriaId, boolean esAdmin) {
        convocatorias.findById(convocatoriaId)
                .filter(c -> esAdmin || c.getEstado() != EstadoConvocatoria.BORRADOR)
                .map(Convocatoria::getEstado)
                .orElseThrow(() -> new RecursoNoEncontradoException("Convocatoria no encontrada"));
    }
}
