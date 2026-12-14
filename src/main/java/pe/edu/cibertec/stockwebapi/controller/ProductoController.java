package pe.edu.cibertec.stockwebapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.stockwebapi.dto.ProductoRequest;
import pe.edu.cibertec.stockwebapi.dto.ProductoResponse;
import pe.edu.cibertec.stockwebapi.service.ProductoService;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Consulta cualquier usuario logueado, mantenimiento solo ADMIN")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @Operation(summary = "Listar productos", description = "Filtros opcionales por categoría y texto (nombre, código o marca). Con todos=true incluye los dados de baja")
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(defaultValue = "false") boolean todos,
                                         @RequestParam(required = false) Long idCategoria,
                                         @RequestParam(required = false) String buscar) {
        return productoService.listar(todos, idCategoria, buscar);
    }

    @Operation(summary = "Obtener producto por id")
    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtener(id);
    }

    @Operation(summary = "Registrar producto", description = "Nace con stock 0, el stock se carga con una entrada")
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @Operation(summary = "Actualizar producto", description = "No cambia el stock")
    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(id, request);
    }

    @Operation(summary = "Dar de baja producto", description = "Borrado lógico, el kardex se conserva")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        productoService.desactivar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Reactivar producto")
    @PutMapping("/{id}/reactivar")
    public ProductoResponse reactivar(@PathVariable Long id) {
        return productoService.reactivar(id);
    }
}
