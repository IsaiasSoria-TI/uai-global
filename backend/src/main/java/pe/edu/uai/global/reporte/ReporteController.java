package pe.edu.uai.global.reporte;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import pe.edu.uai.global.reporte.dto.Indicadores;
import pe.edu.uai.global.reporte.dto.ReporteResponse;

@RestController
@RequestMapping("/api/admin/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService service;

    @GetMapping
    public ReporteResponse reporte() {
        return service.reporte();
    }

    @GetMapping("/indicadores")
    public Indicadores indicadores() {
        return service.indicadores();
    }
}
