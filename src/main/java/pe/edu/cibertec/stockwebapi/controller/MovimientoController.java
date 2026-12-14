package pe.edu.cibertec.stockwebapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.stockwebapi.dto.MovimientoRequest;
import pe.edu.cibertec.stockwebapi.dto.MovimientoResponse;
import pe.edu.cibertec.stockwebapi.model.TipoMovimiento;
import pe.edu.cibertec.stockwebapi.service.MovimientoService;

import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
@Tag(name = "Movimientos de inventario", description = "Entradas (ADMIN, ALMACENERO), salidas (los tres roles) y kardex")
public class MovimientoController {

    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @Operation(summary = "Listar movimientos", description = "Del más reciente al más antiguo, filtros opcionales por producto y tipo")
    @GetMapping
    public List<MovimientoResponse> listar(@RequestParam(required = false) Long idProducto,
                                           @RequestParam(required = false) TipoMovimiento tipo) {
        return movimientoService.listar(idProducto, tipo);
    }

    @Operation(summary = "Kardex de un producto", description = "Movimientos en orden cronológico con el stock antes y después")
    @GetMapping("/kardex/{idProducto}")
    public List<MovimientoResponse> kardex(@PathVariable Long idProducto) {
        return movimientoService.kardex(idProducto);
    }

    @Operation(summary = "Registrar entrada", description = "Compra o reposición, suma al stock")
    @PostMapping("/entrada")
    public ResponseEntity<MovimientoResponse> entrada(@Valid @RequestBody MovimientoRequest request,
                                                      @Parameter(hidden = true) Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movimientoService.registrarEntrada(request, authentication.getName()));
    }

    @Operation(summary = "Registrar salida", description = "Venta o despacho, resta del stock. Da 409 si no alcanza")
    @PostMapping("/salida")
    public ResponseEntity<MovimientoResponse> salida(@Valid @RequestBody MovimientoRequest request,
                                                     @Parameter(hidden = true) Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movimientoService.registrarSalida(request, authentication.getName()));
    }
}
