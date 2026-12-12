package pe.edu.cibertec.stockwebapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.cibertec.stockwebapi.model.Acceso;

import java.util.List;

public interface AccesoRepository extends JpaRepository<Acceso, Long> {

    List<Acceso> findTop100ByOrderByFechaDescIdDesc();

    List<Acceso> findTop100ByUsernameOrderByFechaDescIdDesc(String username);
}
