package pe.edu.cibertec.stockwebapi.dto;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String marca,
        String modelo,
        Long idCategoria,
        String categoria,
        Long idProveedor,
        String proveedor,
        BigDecimal precio,
        Integer stock,
        Integer stockMinimo,
        boolean stockBajo,
        Boolean activo
) {
}
