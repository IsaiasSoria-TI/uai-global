package pe.edu.uai.global.postulacion;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "documento")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "postulacion_id")
    private Postulacion postulacion;

    @Column(nullable = false, length = 40)
    private String tipo;

    @Column(name = "nombre_archivo", nullable = false, length = 200)
    private String nombreArchivo;

    @Column(name = "ruta_almacenamiento", nullable = false, length = 400)
    private String rutaAlmacenamiento;

    @Column(name = "tamano_bytes", nullable = false)
    private long tamanoBytes;

    @CreationTimestamp
    @Column(name = "subido_en", nullable = false, updatable = false)
    private Instant subidoEn;
}
