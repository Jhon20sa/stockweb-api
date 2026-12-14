package pe.edu.cibertec.stockwebapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.stockwebapi.dto.UsuarioRequest;
import pe.edu.cibertec.stockwebapi.dto.UsuarioResponse;
import pe.edu.cibertec.stockwebapi.service.UsuarioService;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Control de acceso, solo ADMIN")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Listar usuarios")
    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @Operation(summary = "Registrar usuario", description = "Rol ADMIN, ALMACENERO o VENDEDOR")
    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request));
    }

    @Operation(summary = "Activar usuario")
    @PutMapping("/{id}/activar")
    public UsuarioResponse activar(@PathVariable Long id, @Parameter(hidden = true) Authentication authentication) {
        return usuarioService.cambiarEstado(id, true, authentication.getName());
    }

    @Operation(summary = "Desactivar usuario", description = "Ya no puede iniciar sesión. No se puede desactivar a uno mismo")
    @PutMapping("/{id}/desactivar")
    public UsuarioResponse desactivar(@PathVariable Long id, @Parameter(hidden = true) Authentication authentication) {
        return usuarioService.cambiarEstado(id, false, authentication.getName());
    }
}
