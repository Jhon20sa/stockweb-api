package pe.edu.cibertec.stockwebapi.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.cibertec.stockwebapi.dto.MovimientoRequest;
import pe.edu.cibertec.stockwebapi.dto.MovimientoResponse;
import pe.edu.cibertec.stockwebapi.exception.ReglaNegocioException;
import pe.edu.cibertec.stockwebapi.model.Movimiento;
import pe.edu.cibertec.stockwebapi.model.Producto;
import pe.edu.cibertec.stockwebapi.model.Rol;
import pe.edu.cibertec.stockwebapi.model.TipoMovimiento;
import pe.edu.cibertec.stockwebapi.model.Usuario;
import pe.edu.cibertec.stockwebapi.repository.MovimientoRepository;
import pe.edu.cibertec.stockwebapi.repository.ProductoRepository;
import pe.edu.cibertec.stockwebapi.repository.UsuarioRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba la regla del stock sin base de datos
@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MovimientoService movimientoService;

    @Test
    void entradaSumaAlStock() {
        Producto laptop = producto(5);
        when(productoRepository.buscarParaMovimiento(1L)).thenReturn(Optional.of(laptop));
        when(usuarioRepository.findByUsername("almacen")).thenReturn(Optional.of(usuario()));
        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        MovimientoResponse respuesta = movimientoService.registrarEntrada(
                new MovimientoRequest(1L, 3, "Compra", "F001-123"), "almacen");

        assertThat(laptop.getStock()).isEqualTo(8);
        assertThat(respuesta.tipo()).isEqualTo(TipoMovimiento.ENTRADA);
        assertThat(respuesta.stockAnterior()).isEqualTo(5);
        assertThat(respuesta.stockNuevo()).isEqualTo(8);
    }

    @Test
    void salidaSinStockSuficienteNoSeGuarda() {
        Producto laptop = producto(2);
        when(productoRepository.buscarParaMovimiento(1L)).thenReturn(Optional.of(laptop));

        assertThatThrownBy(() -> movimientoService.registrarSalida(
                new MovimientoRequest(1L, 3, "Venta", null), "vendedor"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Stock insuficiente");

        assertThat(laptop.getStock()).isEqualTo(2);
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    void productoDadoDeBajaNoAceptaMovimientos() {
        Producto laptop = producto(10);
        laptop.setActivo(false);
        when(productoRepository.buscarParaMovimiento(1L)).thenReturn(Optional.of(laptop));

        assertThatThrownBy(() -> movimientoService.registrarSalida(
                new MovimientoRequest(1L, 1, "Venta", null), "vendedor"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("dado de baja");
    }

    private Producto producto(int stock) {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setCodigo("LAP-001");
        producto.setNombre("Laptop 15.6 Core i5");
        producto.setStock(stock);
        producto.setStockMinimo(3);
        return producto;
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setUsername("almacen");
        usuario.setRol(Rol.ALMACENERO);
        return usuario;
    }
}
