package pe.edu.cibertec.stockwebapi.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MovimientoRequest(
        @NotNull(message = "El producto es obligatorio")
        Long idProducto,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a 0")
        @Max(value = 10000, message = "La cantidad es como máximo 10000")
        Integer cantidad,

        @Size(max = 200, message = "El motivo tiene máximo 200 caracteres")
        String motivo,

        @Size(max = 30, message = "La referencia tiene máximo 30 caracteres")
        String referencia
) {
}
