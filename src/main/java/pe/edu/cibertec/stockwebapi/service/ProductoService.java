package pe.edu.cibertec.stockwebapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.stockwebapi.dto.ProductoRequest;
import pe.edu.cibertec.stockwebapi.dto.ProductoResponse;
import pe.edu.cibertec.stockwebapi.exception.RecursoNoEncontradoException;
import pe.edu.cibertec.stockwebapi.exception.ReglaNegocioException;
import pe.edu.cibertec.stockwebapi.mapper.ProductoMapper;
import pe.edu.cibertec.stockwebapi.model.Categoria;
import pe.edu.cibertec.stockwebapi.model.Producto;
import pe.edu.cibertec.stockwebapi.model.Proveedor;
import pe.edu.cibertec.stockwebapi.repository.CategoriaRepository;
import pe.edu.cibertec.stockwebapi.repository.ProductoRepository;
import pe.edu.cibertec.stockwebapi.repository.ProveedorRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProveedorRepository proveedorRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository,
                           ProveedorRepository proveedorRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.proveedorRepository = proveedorRepository;
    }

    public List<ProductoResponse> listar(boolean todos, Long idCategoria, String buscar) {
        String texto = (buscar == null || buscar.isBlank()) ? null : buscar.trim();
        return productoRepository.buscar(todos, idCategoria, texto).stream()
                .map(ProductoMapper::toResponse)
                .toList();
    }

    public ProductoResponse obtener(Long id) {
        return ProductoMapper.toResponse(productoRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id)));
    }

    public List<ProductoResponse> listarStockBajo() {
        return productoRepository.listarStockBajo().stream()
                .map(ProductoMapper::toResponse)
                .toList();
    }

    // El producto nace con stock 0, el stock inicial se registra como una entrada
    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        String codigo = request.codigo().trim().toUpperCase();
        if (productoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new ReglaNegocioException("Ya existe un producto con código " + codigo);
        }
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        copiarDatos(request, producto);
        return ProductoMapper.toResponse(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        String codigo = request.codigo().trim().toUpperCase();
        if (productoRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new ReglaNegocioException("Ya existe un producto con código " + codigo);
        }
        producto.setCodigo(codigo);
        copiarDatos(request, producto);
        return ProductoMapper.toResponse(productoRepository.save(producto));
    }

    // Borrado lógico: el producto deja de aparecer pero su kardex se conserva
    @Transactional
    public void desactivar(Long id) {
        Producto producto = buscar(id);
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    @Transactional
    public ProductoResponse reactivar(Long id) {
        Producto producto = buscar(id);
        producto.setActivo(true);
        return ProductoMapper.toResponse(productoRepository.save(producto));
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
    }

    private void copiarDatos(ProductoRequest request, Producto producto) {
        Categoria categoria = categoriaRepository.findById(request.idCategoria())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + request.idCategoria()));

        Proveedor proveedor = null;
        if (request.idProveedor() != null) {
            proveedor = proveedorRepository.findById(request.idProveedor())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado: " + request.idProveedor()));
            if (!proveedor.getActivo()) {
                throw new ReglaNegocioException("El proveedor " + proveedor.getRazonSocial() + " está desactivado");
            }
        }

        producto.setNombre(request.nombre().trim());
        producto.setMarca(request.marca().trim());
        producto.setModelo(request.modelo());
        producto.setCategoria(categoria);
        producto.setProveedor(proveedor);
        producto.setPrecio(request.precio());
        producto.setStockMinimo(request.stockMinimo());
    }
}
