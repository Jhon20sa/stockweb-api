package pe.edu.cibertec.stockwebapi.mapper;

import pe.edu.cibertec.stockwebapi.dto.CategoriaResponse;
import pe.edu.cibertec.stockwebapi.model.Categoria;

public final class CategoriaMapper {

    private CategoriaMapper() {
    }

    public static CategoriaResponse toResponse(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion());
    }
}
