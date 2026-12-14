package pe.edu.uai.global.costo;

import java.math.BigDecimal;

import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import pe.edu.uai.global.convenio.Universidad;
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
@Table(name = "costo_destino")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CostoDestino {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "universidad_id")
    private Universidad universidad;

    @Column(nullable = false, length = 80)
    private String concepto;

    @Column(name = "monto_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoMensual;

    @Column(nullable = false, length = 3)
    private String moneda;
}
