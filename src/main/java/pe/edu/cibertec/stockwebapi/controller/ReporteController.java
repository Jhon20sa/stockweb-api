package pe.edu.cibertec.stockwebapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.cibertec.stockwebapi.dto.ProductoResponse;
import pe.edu.cibertec.stockwebapi.dto.ResumenResponse;
import pe.edu.cibertec.stockwebapi.service.ProductoService;
import pe.edu.cibertec.stockwebapi.service.ReporteService;

import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Resumen del inventario y alertas de stock")
public class ReporteController {

    private final ReporteService reporteService;
    private final ProductoService productoService;

    public ReporteController(ReporteService reporteService, ProductoService productoService) {
        this.reporteService = reporteService;
        this.productoService = productoService;
    }

    @Operation(summary = "Resumen del inventario", description = "Productos activos, con stock bajo, valor del inventario y movimientos de hoy")
    @GetMapping("/resumen")
    public ResumenResponse resumen() {
        return reporteService.resumen();
    }

    @Operation(summary = "Productos con stock bajo", description = "Stock igual o menor al stock mínimo")
    @GetMapping("/stock-bajo")
    public List<ProductoResponse> stockBajo() {
        return productoService.listarStockBajo();
    }
}
