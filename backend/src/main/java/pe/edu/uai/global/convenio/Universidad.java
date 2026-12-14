package pe.edu.uai.global.convenio;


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
@Table(name = "universidad")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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
}
