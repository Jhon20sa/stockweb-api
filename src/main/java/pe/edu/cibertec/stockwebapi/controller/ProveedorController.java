package pe.edu.cibertec.stockwebapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.stockwebapi.dto.ProveedorRequest;
import pe.edu.cibertec.stockwebapi.dto.ProveedorResponse;
import pe.edu.cibertec.stockwebapi.service.ProveedorService;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
@Tag(name = "Proveedores", description = "Consulta ADMIN y ALMACENERO, mantenimiento solo ADMIN")
public class ProveedorController {

    private final ProveedorService proveedorService;

    public ProveedorController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @Operation(summary = "Listar proveedores", description = "Con todos=true incluye los desactivados")
    @GetMapping
    public List<ProveedorResponse> listar(@RequestParam(defaultValue = "false") boolean todos) {
        return proveedorService.listar(todos);
    }

    @Operation(summary = "Registrar proveedor")
    @PostMapping
    public ResponseEntity<ProveedorResponse> crear(@Valid @RequestBody ProveedorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedorService.crear(request));
    }

    @Operation(summary = "Actualizar proveedor")
    @PutMapping("/{id}")
    public ProveedorResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProveedorRequest request) {
        return proveedorService.actualizar(id, request);
    }

    @Operation(summary = "Desactivar proveedor", description = "Borrado lógico")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        proveedorService.desactivar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Reactivar proveedor")
    @PutMapping("/{id}/reactivar")
    public ProveedorResponse reactivar(@PathVariable Long id) {
        return proveedorService.reactivar(id);
    }
}
