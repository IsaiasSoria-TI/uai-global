package pe.edu.uai.global.convocatoria;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pe.edu.uai.global.common.catalogo.Carrera;
import pe.edu.uai.global.common.catalogo.Nivel;
import pe.edu.uai.global.convenio.Convenio;

@Entity
@Table(name = "convocatoria")
@Getter
@Setter
@NoArgsConstructor
public class Convocatoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "convenio_id")
    private Convenio convenio;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Column(nullable = false, length = 20)
    private String periodo;

    @Column(nullable = false)
    private Integer vacantes;

    @Column(name = "fecha_inicio_postulacion", nullable = false)
    private LocalDate fechaInicioPostulacion;

    @Column(name = "fecha_cierre_postulacion", nullable = false)
    private LocalDate fechaCierrePostulacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoConvocatoria estado;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @ManyToMany
    @JoinTable(name = "convocatoria_carrera",
            joinColumns = @JoinColumn(name = "convocatoria_id"),
            inverseJoinColumns = @JoinColumn(name = "carrera_id"))
    private Set<Carrera> carreras = new LinkedHashSet<>();

    @Column(name = "requisitos_academicos", length = 2000)
    private String requisitosAcademicos;

    @Column(name = "duracion_meses", nullable = false)
    private Integer duracionMeses = 5;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Nivel nivel = Nivel.PREGRADO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Modalidad modalidad = Modalidad.PRESENCIAL;

    @Column(name = "doble_titulacion", nullable = false)
    private boolean dobleTitulacion;

    @Column(name = "ciclo_minimo")
    private Integer cicloMinimo;

    @Column(name = "idioma_requerido", length = 120)
    private String idiomaRequerido;

    @Column(name = "ruta_convalidacion", length = 2000)
    private String rutaConvalidacion;

    @Column(name = "publicado_en")
    private Instant publicadoEn;

    public EstadoVisible estadoVisible(LocalDate hoy) {
        if (estado == EstadoConvocatoria.CERRADA || fechaCierrePostulacion.isBefore(hoy) || !convenio.isActivo()) {
            return EstadoVisible.CERRADA;
        }
        return fechaInicioPostulacion.isAfter(hoy) ? EstadoVisible.PROXIMA : EstadoVisible.ABIERTA;
    }

    /** En pregrado se exige el 6.º ciclo salvo que la convocatoria indique otro. */
    public int cicloMinimoEfectivo() {
        if (cicloMinimo != null) {
            return cicloMinimo;
        }
        return nivel == Nivel.PREGRADO ? 6 : 1;
    }
}
