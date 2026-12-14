package pe.edu.uai.global.alerta;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.alerta.AlertaResponse.Tipo;
import pe.edu.uai.global.auth.Usuario;
import pe.edu.uai.global.auth.UsuarioRepository;
import pe.edu.uai.global.common.error.RecursoNoEncontradoException;
import pe.edu.uai.global.convocatoria.Convocatoria;
import pe.edu.uai.global.convocatoria.ConvocatoriaRepository;
import pe.edu.uai.global.convocatoria.EstadoConvocatoria;
import pe.edu.uai.global.convocatoria.EstadoVisible;
import pe.edu.uai.global.postulacion.EstadoPostulacion;
import pe.edu.uai.global.postulacion.Postulacion;
import pe.edu.uai.global.postulacion.PostulacionRepository;

/** Alertas calculadas al consultar; no se guardan ni se envían por correo. */
@Service
@RequiredArgsConstructor
public class AlertaService {

    private static final int DIAS_CIERRE = 7;
    private static final Duration RECIENTE = Duration.ofDays(14);

    private final UsuarioRepository usuarios;
    private final ConvocatoriaRepository convocatorias;
    private final PostulacionRepository postulaciones;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<AlertaResponse> de(String email) {
        Usuario usuario = usuarios.buscarPorEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        LocalDate hoy = LocalDate.now(clock);
        List<AlertaResponse> alertas = new ArrayList<>();

        for (Convocatoria c : convocatorias.findByEstadoIn(List.of(EstadoConvocatoria.PUBLICADA))) {
            if (c.estadoVisible(hoy) == EstadoVisible.CERRADA || !esPara(c, usuario)) {
                continue;
            }
            if (c.getPublicadoEn() != null && c.getPublicadoEn().isAfter(clock.instant().minus(RECIENTE))) {
                alertas.add(new AlertaResponse("nueva-" + c.getId(), Tipo.NUEVA,
                        "Nueva convocatoria: " + c.getTitulo() + " (" + c.getVacantes() + " vacantes)",
                        c.getId(), c.getFechaCierrePostulacion()));
            }
            long dias = ChronoUnit.DAYS.between(hoy, c.getFechaCierrePostulacion());
            if (c.estadoVisible(hoy) == EstadoVisible.ABIERTA && dias <= DIAS_CIERRE) {
                String plazo = dias == 0 ? "hoy" : dias == 1 ? "mañana" : "en " + dias + " días";
                alertas.add(new AlertaResponse("cierre-" + c.getId(), Tipo.CIERRE,
                        c.getTitulo() + " cierra " + plazo, c.getId(), c.getFechaCierrePostulacion()));
            }
        }

        for (Postulacion p : postulaciones.findByUsuarioId(usuario.getId())) {
            if (p.getEstado() != EstadoPostulacion.BORRADOR
                    && p.getActualizadoEn().isAfter(clock.instant().minus(RECIENTE))) {
                alertas.add(new AlertaResponse("estado-" + p.getId() + "-" + p.getEstado(), Tipo.ESTADO,
                        "Su postulación a " + p.getConvocatoria().getTitulo() + " está " + texto(p.getEstado()),
                        p.getConvocatoria().getId(), LocalDate.ofInstant(p.getActualizadoEn(), clock.getZone())));
            }
        }
        // Primero lo que afecta al estudiante (su postulación), luego los cierres y al final las novedades.
        alertas.sort(Comparator.comparing(AlertaResponse::tipo).reversed());
        return alertas;
    }

    private static boolean esPara(Convocatoria c, Usuario usuario) {
        return usuario.getCarrera() != null
                && c.getCarreras().stream().anyMatch(x -> x.getId().equals(usuario.getCarrera().getId()))
                && (usuario.getNivel() == null || usuario.getNivel() == c.getNivel());
    }

    private static String texto(EstadoPostulacion estado) {
        return switch (estado) {
            case BORRADOR -> "en borrador";
            case ENVIADA -> "enviada";
            case EN_REVISION -> "en revisión";
            case ACEPTADA -> "aceptada";
            case RECHAZADA -> "rechazada";
        };
    }
}
