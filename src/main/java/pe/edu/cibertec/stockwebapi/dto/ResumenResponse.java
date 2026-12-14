package pe.edu.cibertec.stockwebapi.dto;

import java.math.BigDecimal;

// Datos para el panel principal del front
public record ResumenResponse(
        long productosActivos,
        long productosStockBajo,
        BigDecimal valorInventario,
        long entradasHoy,
        long salidasHoy
) {
}
