package pe.edu.cibertec.stockwebapi.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// No lleva stock: el stock solo cambia con movimientos de entrada o salida
public record ProductoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 20, message = "El código tiene máximo 20 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre tiene máximo 120 caracteres")
        String nombre,

        @NotBlank(message = "La marca es obligatoria")
        @Size(max = 50, message = "La marca tiene máximo 50 caracteres")
        String marca,

        @Size(max = 60, message = "El modelo tiene máximo 60 caracteres")
        String modelo,

        @NotNull(message = "La categoría es obligatoria")
        Long idCategoria,

        Long idProveedor,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        @Digits(integer = 8, fraction = 2, message = "El precio admite hasta 2 decimales")
        BigDecimal precio,

        @NotNull(message = "El stock mínimo es obligatorio")
        @PositiveOrZero(message = "El stock mínimo no puede ser negativo")
        @Max(value = 10000, message = "El stock mínimo es como máximo 10000")
        Integer stockMinimo
) {
}
