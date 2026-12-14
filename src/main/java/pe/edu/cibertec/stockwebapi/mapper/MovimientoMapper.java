package pe.edu.cibertec.stockwebapi.mapper;

import pe.edu.cibertec.stockwebapi.dto.MovimientoResponse;
import pe.edu.cibertec.stockwebapi.model.Movimiento;

public final class MovimientoMapper {

    private MovimientoMapper() {
    }

    public static MovimientoResponse toResponse(Movimiento m) {
        return new MovimientoResponse(
                m.getId(),
                m.getTipo(),
                m.getProducto().getId(),
                m.getProducto().getCodigo(),
                m.getProducto().getNombre(),
                m.getCantidad(),
                m.getStockAnterior(),
                m.getStockNuevo(),
                m.getFecha(),
                m.getUsuario().getUsername(),
                m.getMotivo(),
                m.getReferencia());
    }
}
