package pe.edu.cibertec.stockwebapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.stockwebapi.dto.AccesoResponse;
import pe.edu.cibertec.stockwebapi.mapper.AccesoMapper;
import pe.edu.cibertec.stockwebapi.model.Acceso;
import pe.edu.cibertec.stockwebapi.repository.AccesoRepository;
import pe.edu.cibertec.stockwebapi.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AccesoService {

    private final AccesoRepository accesoRepository;
    private final UsuarioRepository usuarioRepository;

    public AccesoService(AccesoRepository accesoRepository, UsuarioRepository usuarioRepository) {
        this.accesoRepository = accesoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Últimos 100 intentos de inicio de sesión, de todos o de un usuario
    public List<AccesoResponse> listar(String username) {
        List<Acceso> accesos = (username == null || username.isBlank())
                ? accesoRepository.findTop100ByOrderByFechaDescIdDesc()
                : accesoRepository.findTop100ByUsernameOrderByFechaDescIdDesc(username.trim());
        return accesos.stream()
                .map(AccesoMapper::toResponse)
                .toList();
    }

    @Transactional
    public void registrar(String username, boolean exitoso, String ip, String detalle) {
        Acceso acceso = new Acceso();
        acceso.setUsername(username);
        acceso.setUsuario(usuarioRepository.findByUsername(username).orElse(null));
        acceso.setFecha(LocalDateTime.now());
        acceso.setExitoso(exitoso);
        acceso.setIp(ip);
        acceso.setDetalle(detalle);
        accesoRepository.save(acceso);
    }
}
