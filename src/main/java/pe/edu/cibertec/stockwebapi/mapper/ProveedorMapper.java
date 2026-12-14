package pe.edu.cibertec.stockwebapi.mapper;

import pe.edu.cibertec.stockwebapi.dto.ProveedorResponse;
import pe.edu.cibertec.stockwebapi.model.Proveedor;

public final class ProveedorMapper {

    private ProveedorMapper() {
    }

    public static ProveedorResponse toResponse(Proveedor p) {
        return new ProveedorResponse(
                p.getId(),
                p.getRuc(),
                p.getRazonSocial(),
                p.getTelefono(),
                p.getEmail(),
                p.getDireccion(),
                p.getActivo());
    }
}
