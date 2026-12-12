package pe.edu.cibertec.stockwebapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.cibertec.stockwebapi.model.Movimiento;
import pe.edu.cibertec.stockwebapi.model.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    @Query("""
            select m from Movimiento m
            join fetch m.producto
            join fetch m.usuario
            where (:idProducto is null or m.producto.id = :idProducto)
              and (:tipo is null or m.tipo = :tipo)
            order by m.fecha desc, m.id desc""")
    List<Movimiento> buscar(@Param("idProducto") Long idProducto, @Param("tipo") TipoMovimiento tipo);

    // Kardex: los movimientos de un producto en orden cronológico
    @Query("""
            select m from Movimiento m
            join fetch m.producto
            join fetch m.usuario
            where m.producto.id = :idProducto
            order by m.fecha, m.id""")
    List<Movimiento> kardex(@Param("idProducto") Long idProducto);

    long countByTipoAndFechaGreaterThanEqual(TipoMovimiento tipo, LocalDateTime desde);
}
