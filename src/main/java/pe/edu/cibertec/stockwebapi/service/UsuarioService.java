package pe.edu.cibertec.stockwebapi.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.stockwebapi.dto.UsuarioRequest;
import pe.edu.cibertec.stockwebapi.dto.UsuarioResponse;
import pe.edu.cibertec.stockwebapi.exception.RecursoNoEncontradoException;
import pe.edu.cibertec.stockwebapi.exception.ReglaNegocioException;
import pe.edu.cibertec.stockwebapi.mapper.UsuarioMapper;
import pe.edu.cibertec.stockwebapi.model.Usuario;
import pe.edu.cibertec.stockwebapi.repository.UsuarioRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAllByOrderByUsernameAsc().stream()
                .map(UsuarioMapper::toResponse)
                .toList();
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new ReglaNegocioException("El usuario " + request.username() + " ya existe");
        }
        Usuario usuario = new Usuario();
        usuario.setUsername(request.username());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setNombreCompleto(request.nombreCompleto().trim());
        usuario.setRol(request.rol());
        return UsuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    // Un usuario desactivado ya no puede iniciar sesión
    @Transactional
    public UsuarioResponse cambiarEstado(Long id, boolean activo, String usernameActual) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
        if (!activo && usuario.getUsername().equals(usernameActual)) {
            throw new ReglaNegocioException("No puedes desactivar tu propio usuario");
        }
        usuario.setActivo(activo);
        return UsuarioMapper.toResponse(usuarioRepository.save(usuario));
    }
}
