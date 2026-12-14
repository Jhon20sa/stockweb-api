package pe.edu.cibertec.stockwebapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.cibertec.stockwebapi.model.Categoria;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
