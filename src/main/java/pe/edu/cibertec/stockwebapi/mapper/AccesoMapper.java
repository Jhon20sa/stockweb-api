package pe.edu.cibertec.stockwebapi.mapper;

import pe.edu.cibertec.stockwebapi.dto.AccesoResponse;
import pe.edu.cibertec.stockwebapi.model.Acceso;

public final class AccesoMapper {

    private AccesoMapper() {
    }

    public static AccesoResponse toResponse(Acceso a) {
        return new AccesoResponse(a.getId(), a.getUsername(), a.getFecha(), a.getExitoso(), a.getIp(), a.getDetalle());
    }
}
