package pe.edu.cibertec.stockwebapi.dto;

import pe.edu.cibertec.stockwebapi.model.Rol;

public record LoginResponse(
        String token,
        String username,
        String nombreCompleto,
        Rol rol
) {
}
