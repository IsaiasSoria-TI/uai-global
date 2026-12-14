package pe.edu.uai.global.convenio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Foto subida desde el portal. Va en su propia tabla para que los listados no la carguen. */
@Entity
@Table(name = "imagen_universidad")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ImagenUniversidad {

    @Id
    @Column(name = "universidad_id")
    private Long universidadId;

    @Column(nullable = false)
    private byte[] contenido;
}
