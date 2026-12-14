package pe.edu.cibertec.stockwebapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.stockwebapi.dto.MovimientoRequest;
import pe.edu.cibertec.stockwebapi.dto.MovimientoResponse;
import pe.edu.cibertec.stockwebapi.exception.RecursoNoEncontradoException;
import pe.edu.cibertec.stockwebapi.exception.ReglaNegocioException;
import pe.edu.cibertec.stockwebapi.mapper.MovimientoMapper;
import pe.edu.cibertec.stockwebapi.model.Movimiento;
import pe.edu.cibertec.stockwebapi.model.Producto;
import pe.edu.cibertec.stockwebapi.model.TipoMovimiento;
import pe.edu.cibertec.stockwebapi.model.Usuario;
import pe.edu.cibertec.stockwebapi.repository.MovimientoRepository;
import pe.edu.cibertec.stockwebapi.repository.ProductoRepository;
import pe.edu.cibertec.stockwebapi.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public MovimientoService(MovimientoRepository movimientoRepository, ProductoRepository productoRepository,
                             UsuarioRepository usuarioRepository) {
        this.movimientoRepository = movimientoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<MovimientoResponse> listar(Long idProducto, TipoMovimiento tipo) {
        return movimientoRepository.buscar(idProducto, tipo).stream()
                .map(MovimientoMapper::toResponse)
                .toList();
    }

    public List<MovimientoResponse> kardex(Long idProducto) {
        if (!productoRepository.existsById(idProducto)) {
            throw new RecursoNoEncontradoException("Producto no encontrado: " + idProducto);
        }
        return movimientoRepository.kardex(idProducto).stream()
                .map(MovimientoMapper::toResponse)
                .toList();
    }

    @Transactional
    public MovimientoResponse registrarEntrada(MovimientoRequest request, String username) {
        return registrar(TipoMovimiento.ENTRADA, request, username);
    }

    @Transactional
    public MovimientoResponse registrarSalida(MovimientoRequest request, String username) {
        return registrar(TipoMovimiento.SALIDA, request, username);
    }

    // Actualiza el stock y guarda el movimiento en la misma transacción: si algo falla, no se guarda nada
    private MovimientoResponse registrar(TipoMovimiento tipo, MovimientoRequest request, String username) {
        Producto producto = productoRepository.buscarParaMovimiento(request.idProducto())
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + request.idProducto()));
        if (!producto.getActivo()) {
            throw new ReglaNegocioException("El producto " + producto.getCodigo() + " está dado de baja");
        }

        int stockAnterior = producto.getStock();
        int stockNuevo = tipo == TipoMovimiento.ENTRADA
                ? stockAnterior + request.cantidad()
                : stockAnterior - request.cantidad();
        if (stockNuevo < 0) {
            throw new ReglaNegocioException("Stock insuficiente para " + producto.getCodigo()
                    + ": hay " + stockAnterior + " y se piden " + request.cantidad());
        }

        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + username));

        producto.setStock(stockNuevo);
        productoRepository.save(producto);

        Movimiento movimiento = new Movimiento();
        movimiento.setTipo(tipo);
        movimiento.setProducto(producto);
        movimiento.setCantidad(request.cantidad());
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockNuevo(stockNuevo);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setUsuario(usuario);
        movimiento.setMotivo(request.motivo());
        movimiento.setReferencia(request.referencia());
        return MovimientoMapper.toResponse(movimientoRepository.save(movimiento));
    }
}
