package pe.edu.cibertec.stockwebapi.dto;

import pe.edu.cibertec.stockwebapi.model.TipoMovimiento;

import java.time.LocalDateTime;

public record MovimientoResponse(
        Long id,
        TipoMovimiento tipo,
        Long idProducto,
        String codigoProducto,
        String producto,
        Integer cantidad,
        Integer stockAnterior,
        Integer stockNuevo,
        LocalDateTime fecha,
        String usuario,
        String motivo,
        String referencia
) {
}
