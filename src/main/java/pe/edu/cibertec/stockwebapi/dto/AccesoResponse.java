package pe.edu.cibertec.stockwebapi.dto;

import java.time.LocalDateTime;

public record AccesoResponse(
        Long id,
        String username,
        LocalDateTime fecha,
        Boolean exitoso,
        String ip,
        String detalle
) {
}
