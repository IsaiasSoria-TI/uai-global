package pe.edu.uai.global.formato;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "formato")
@Getter
@Setter
@NoArgsConstructor
public class Formato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "convocatoria_id", nullable = false)
    private Long convocatoriaId;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 500)
    private String url;

    @Column(name = "ruta_almacenamiento", length = 400)
    private String rutaAlmacenamiento;

    @Column(name = "nombre_archivo", length = 200)
    private String nombreArchivo;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;
}
