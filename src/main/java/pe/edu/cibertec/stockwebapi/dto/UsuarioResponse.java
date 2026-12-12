package pe.edu.cibertec.stockwebapi.dto;

import pe.edu.cibertec.stockwebapi.model.Rol;

public record UsuarioResponse(
        Long id,
        String username,
        String nombreCompleto,
        Rol rol,
        Boolean activo
) {
}
