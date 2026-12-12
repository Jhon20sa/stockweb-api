package pe.edu.cibertec.stockwebapi.mapper;

import pe.edu.cibertec.stockwebapi.dto.ProductoResponse;
import pe.edu.cibertec.stockwebapi.model.Producto;
import pe.edu.cibertec.stockwebapi.model.Proveedor;

// Se usa dentro de una transacción, para poder leer la categoría y el proveedor
public final class ProductoMapper {

    private ProductoMapper() {
    }

    public static ProductoResponse toResponse(Producto p) {
        Proveedor proveedor = p.getProveedor();
        return new ProductoResponse(
                p.getId(),
                p.getCodigo(),
                p.getNombre(),
                p.getMarca(),
                p.getModelo(),
                p.getCategoria().getId(),
                p.getCategoria().getNombre(),
                proveedor != null ? proveedor.getId() : null,
                proveedor != null ? proveedor.getRazonSocial() : null,
                p.getPrecio(),
                p.getStock(),
                p.getStockMinimo(),
                p.getStock() <= p.getStockMinimo(),
                p.getActivo());
    }
}
