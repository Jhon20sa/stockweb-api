package pe.edu.cibertec.stockwebapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.cibertec.stockwebapi.model.Proveedor;

import java.util.List;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    List<Proveedor> findAllByOrderByRazonSocialAsc();

    List<Proveedor> findByActivoTrueOrderByRazonSocialAsc();

    boolean existsByRuc(String ruc);

    boolean existsByRucAndIdNot(String ruc, Long id);
}
