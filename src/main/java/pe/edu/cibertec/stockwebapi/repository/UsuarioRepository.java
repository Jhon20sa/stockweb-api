package pe.edu.cibertec.stockwebapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.cibertec.stockwebapi.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
}