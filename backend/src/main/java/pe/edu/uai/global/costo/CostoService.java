package pe.edu.uai.global.costo;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.convenio.Universidad;
import pe.edu.uai.global.costo.dto.DesgloseCostos;

@Service
@RequiredArgsConstructor
public class CostoService {

    public static final String ALOJAMIENTO = "Alojamiento";
    public static final String ALIMENTACION = "Alimentación";
    public static final String TRANSPORTE = "Transporte";

    private final CostoDestinoRepository repository;

    /** Costos mensuales en soles de cada universidad, por concepto. */
    public Map<Long, Map<String, BigDecimal>> mensuales(Collection<Long> universidadIds) {
        Map<Long, Map<String, BigDecimal>> resultado = new HashMap<>();
        for (CostoDestino costo : repository.findByUniversidadIdIn(universidadIds)) {
            if ("PEN".equals(costo.getMoneda())) {
                resultado.computeIfAbsent(costo.getUniversidad().getId(), id -> new HashMap<>())
                        .put(costo.getConcepto(), costo.getMontoMensual());
            }
        }
        return resultado;
    }

    public static DesgloseCostos desglose(Universidad universidad, Map<String, BigDecimal> mensuales, int meses) {
        return DesgloseCostos.calcular(universidad.getCostoPasaje(), universidad.getCostoVisa(),
                universidad.getCostoSeguro(), mensuales.getOrDefault(ALOJAMIENTO, BigDecimal.ZERO),
                mensuales.getOrDefault(ALIMENTACION, BigDecimal.ZERO),
                mensuales.getOrDefault(TRANSPORTE, BigDecimal.ZERO), meses);
    }
}
