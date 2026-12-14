package pe.edu.uai.global.convenio;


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
@Table(name = "universidad")
@Getter
@Setter
@NoArgsConstructor
public class Universidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String pais;

    @Column(nullable = false, length = 80)
    private String ciudad;

    @Column(name = "sitio_web", length = 200)
    private String sitioWeb;

    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    @Column(length = 120)
    private String clima;

    @Column(name = "costo_pasaje", nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal costoPasaje = java.math.BigDecimal.ZERO;

    @Column(name = "costo_visa", nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal costoVisa = java.math.BigDecimal.ZERO;

    @Column(name = "costo_seguro", nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal costoSeguro = java.math.BigDecimal.ZERO;
}
