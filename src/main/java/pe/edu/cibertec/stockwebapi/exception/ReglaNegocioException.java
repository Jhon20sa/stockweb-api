package pe.edu.cibertec.stockwebapi.exception;

// Se responde con 409, por ejemplo una salida sin stock suficiente
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
