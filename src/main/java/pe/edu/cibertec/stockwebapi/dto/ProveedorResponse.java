package pe.edu.cibertec.stockwebapi.dto;

public record ProveedorResponse(
        Long id,
        String ruc,
        String razonSocial,
        String telefono,
        String email,
        String direccion,
        Boolean activo
) {
}
