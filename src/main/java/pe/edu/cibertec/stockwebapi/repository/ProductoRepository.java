package pe.edu.cibertec.stockwebapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.cibertec.stockwebapi.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}