package pe.edu.cibertec.stockwebapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProveedorRequest(
        @NotBlank(message = "El RUC es obligatorio")
        @Pattern(regexp = "(10|15|17|20)\\d{9}", message = "El RUC debe tener 11 dígitos y empezar con 10, 15, 17 o 20")
        String ruc,

        @NotBlank(message = "La razón social es obligatoria")
        @Size(max = 120, message = "La razón social tiene máximo 120 caracteres")
        String razonSocial,

        @Pattern(regexp = "\\d{7,9}", message = "El teléfono debe tener de 7 a 9 dígitos")
        String telefono,

        @Email(message = "El correo no es válido")
        @Size(max = 100, message = "El correo tiene máximo 100 caracteres")
        String email,

        @Size(max = 150, message = "La dirección tiene máximo 150 caracteres")
        String direccion
) {
}
