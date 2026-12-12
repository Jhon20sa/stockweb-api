package pe.edu.cibertec.stockwebapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.cibertec.stockwebapi.dto.AccesoResponse;
import pe.edu.cibertec.stockwebapi.service.AccesoService;

import java.util.List;

@RestController
@RequestMapping("/api/accesos")
@Tag(name = "Registro de accesos", description = "Intentos de inicio de sesión, solo ADMIN")
public class AccesoController {

    private final AccesoService accesoService;

    public AccesoController(AccesoService accesoService) {
        this.accesoService = accesoService;
    }

    @Operation(summary = "Últimos 100 accesos", description = "Filtro opcional por usuario")
    @GetMapping
    public List<AccesoResponse> listar(@RequestParam(required = false) String username) {
        return accesoService.listar(username);
    }
}
