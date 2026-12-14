package pe.edu.cibertec.stockwebapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.stockwebapi.dto.ResumenResponse;
import pe.edu.cibertec.stockwebapi.model.TipoMovimiento;
import pe.edu.cibertec.stockwebapi.repository.MovimientoRepository;
import pe.edu.cibertec.stockwebapi.repository.ProductoRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class ReporteService {

    private final ProductoRepository productoRepository;
    private final MovimientoRepository movimientoRepository;

    public ReporteService(ProductoRepository productoRepository, MovimientoRepository movimientoRepository) {
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
    }

    public ResumenResponse resumen() {
        LocalDateTime inicioDelDia = LocalDate.now().atStartOfDay();
        return new ResumenResponse(
                productoRepository.countByActivoTrue(),
                productoRepository.contarStockBajo(),
                productoRepository.valorInventario(),
                movimientoRepository.countByTipoAndFechaGreaterThanEqual(TipoMovimiento.ENTRADA, inicioDelDia),
                movimientoRepository.countByTipoAndFechaGreaterThanEqual(TipoMovimiento.SALIDA, inicioDelDia));
    }
}
