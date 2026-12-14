package pe.edu.cibertec.stockwebapi.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import pe.edu.cibertec.stockwebapi.dto.LoginRequest;
import pe.edu.cibertec.stockwebapi.dto.LoginResponse;
import pe.edu.cibertec.stockwebapi.model.Usuario;
import pe.edu.cibertec.stockwebapi.repository.UsuarioRepository;
import pe.edu.cibertec.stockwebapi.security.JwtService;

// Sin @Transactional: el intento fallido se guarda aunque el login lance la excepción
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final AccesoService accesoService;

    public AuthService(AuthenticationManager authenticationManager, UsuarioRepository usuarioRepository,
                       JwtService jwtService, AccesoService accesoService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.accesoService = accesoService;
    }

    public LoginResponse login(LoginRequest request, String ip) {
        String username = request.username().trim();
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, request.password()));
        } catch (AuthenticationException ex) {
            String detalle = ex instanceof DisabledException ? "Usuario desactivado" : "Credenciales incorrectas";
            accesoService.registrar(username, false, ip, detalle);
            throw ex;
        }

        Usuario usuario = usuarioRepository.findByUsername(username).orElseThrow();
        accesoService.registrar(username, true, ip, "Inicio de sesión correcto");
        String token = jwtService.generarToken(usuario);
        return new LoginResponse(token, usuario.getUsername(), usuario.getNombreCompleto(), usuario.getRol());
    }
}
