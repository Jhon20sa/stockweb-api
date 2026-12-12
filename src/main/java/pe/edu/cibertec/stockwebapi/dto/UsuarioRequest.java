package pe.edu.cibertec.stockwebapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pe.edu.cibertec.stockwebapi.model.Rol;

public record UsuarioRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Pattern(regexp = "[a-z0-9._]{4,50}", message = "El usuario lleva de 4 a 50 letras minúsculas, números, punto o guion bajo")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 60, message = "La contraseña tiene de 6 a 60 caracteres")
        String password,

        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 100, message = "El nombre completo tiene máximo 100 caracteres")
        String nombreCompleto,

        @NotNull(message = "El rol es obligatorio: ADMIN, ALMACENERO o VENDEDOR")
        Rol rol
) {
}
