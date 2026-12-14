package pe.edu.cibertec.stockwebapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.stockwebapi.dto.CategoriaRequest;
import pe.edu.cibertec.stockwebapi.dto.CategoriaResponse;
import pe.edu.cibertec.stockwebapi.exception.RecursoNoEncontradoException;
import pe.edu.cibertec.stockwebapi.exception.ReglaNegocioException;
import pe.edu.cibertec.stockwebapi.mapper.CategoriaMapper;
import pe.edu.cibertec.stockwebapi.model.Categoria;
import pe.edu.cibertec.stockwebapi.repository.CategoriaRepository;
import pe.edu.cibertec.stockwebapi.repository.ProductoRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAllByOrderByNombreAsc().stream()
                .map(CategoriaMapper::toResponse)
                .toList();
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe la categoría " + nombre);
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(request.descripcion());
        return CategoriaMapper.toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ReglaNegocioException("Ya existe la categoría " + nombre);
        }
        categoria.setNombre(nombre);
        categoria.setDescripcion(request.descripcion());
        return CategoriaMapper.toResponse(categoriaRepository.save(categoria));
    }

    // Solo se elimina si no tiene productos, para no dejar productos sin categoría
    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        long productos = productoRepository.countByCategoriaId(id);
        if (productos > 0) {
            throw new ReglaNegocioException("La categoría " + categoria.getNombre()
                    + " tiene " + productos + " producto(s), no se puede eliminar");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + id));
    }
}
