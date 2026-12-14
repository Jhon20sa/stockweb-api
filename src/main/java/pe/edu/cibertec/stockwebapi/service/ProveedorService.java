package pe.edu.cibertec.stockwebapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.stockwebapi.dto.ProveedorRequest;
import pe.edu.cibertec.stockwebapi.dto.ProveedorResponse;
import pe.edu.cibertec.stockwebapi.exception.RecursoNoEncontradoException;
import pe.edu.cibertec.stockwebapi.exception.ReglaNegocioException;
import pe.edu.cibertec.stockwebapi.mapper.ProveedorMapper;
import pe.edu.cibertec.stockwebapi.model.Proveedor;
import pe.edu.cibertec.stockwebapi.repository.ProveedorRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    public ProveedorService(ProveedorRepository proveedorRepository) {
        this.proveedorRepository = proveedorRepository;
    }

    public List<ProveedorResponse> listar(boolean todos) {
        List<Proveedor> proveedores = todos
                ? proveedorRepository.findAllByOrderByRazonSocialAsc()
                : proveedorRepository.findByActivoTrueOrderByRazonSocialAsc();
        return proveedores.stream()
                .map(ProveedorMapper::toResponse)
                .toList();
    }

    @Transactional
    public ProveedorResponse crear(ProveedorRequest request) {
        if (proveedorRepository.existsByRuc(request.ruc())) {
            throw new ReglaNegocioException("Ya existe un proveedor con RUC " + request.ruc());
        }
        Proveedor proveedor = new Proveedor();
        copiarDatos(request, proveedor);
        return ProveedorMapper.toResponse(proveedorRepository.save(proveedor));
    }

    @Transactional
    public ProveedorResponse actualizar(Long id, ProveedorRequest request) {
        Proveedor proveedor = buscar(id);
        if (proveedorRepository.existsByRucAndIdNot(request.ruc(), id)) {
            throw new ReglaNegocioException("Ya existe un proveedor con RUC " + request.ruc());
        }
        copiarDatos(request, proveedor);
        return ProveedorMapper.toResponse(proveedorRepository.save(proveedor));
    }

    // Borrado lógico: el proveedor queda en los productos que ya tenía
    @Transactional
    public void desactivar(Long id) {
        Proveedor proveedor = buscar(id);
        proveedor.setActivo(false);
        proveedorRepository.save(proveedor);
    }

    @Transactional
    public ProveedorResponse reactivar(Long id) {
        Proveedor proveedor = buscar(id);
        proveedor.setActivo(true);
        return ProveedorMapper.toResponse(proveedorRepository.save(proveedor));
    }

    private Proveedor buscar(Long id) {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado: " + id));
    }

    private void copiarDatos(ProveedorRequest request, Proveedor proveedor) {
        proveedor.setRuc(request.ruc());
        proveedor.setRazonSocial(request.razonSocial().trim());
        proveedor.setTelefono(request.telefono());
        proveedor.setEmail(request.email());
        proveedor.setDireccion(request.direccion());
    }
}
