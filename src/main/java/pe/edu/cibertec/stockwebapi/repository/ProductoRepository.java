package pe.edu.cibertec.stockwebapi.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.cibertec.stockwebapi.model.Producto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // JOIN FETCH trae la categoría y el proveedor en la misma consulta
    @Query("""
            select p from Producto p
            join fetch p.categoria
            left join fetch p.proveedor
            where (:todos = true or p.activo = true)
              and (:idCategoria is null or p.categoria.id = :idCategoria)
              and (:texto is null
                   or lower(p.nombre) like lower(concat('%', :texto, '%'))
                   or lower(p.codigo) like lower(concat('%', :texto, '%'))
                   or lower(p.marca) like lower(concat('%', :texto, '%')))
            order by p.nombre""")
    List<Producto> buscar(@Param("todos") boolean todos,
                          @Param("idCategoria") Long idCategoria,
                          @Param("texto") String texto);

    @Query("""
            select p from Producto p
            join fetch p.categoria
            left join fetch p.proveedor
            where p.id = :id""")
    Optional<Producto> buscarPorId(@Param("id") Long id);

    @Query("""
            select p from Producto p
            join fetch p.categoria
            left join fetch p.proveedor
            where p.activo = true and p.stock <= p.stockMinimo
            order by p.stock, p.nombre""")
    List<Producto> listarStockBajo();

    // Bloquea la fila mientras se registra el movimiento, así dos ventas a la vez no dejan mal el stock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> buscarParaMovimiento(@Param("id") Long id);

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    long countByCategoriaId(Long idCategoria);

    long countByActivoTrue();

    @Query("select count(p) from Producto p where p.activo = true and p.stock <= p.stockMinimo")
    long contarStockBajo();

    @Query("select coalesce(sum(p.precio * p.stock), 0) from Producto p where p.activo = true")
    BigDecimal valorInventario();
}
