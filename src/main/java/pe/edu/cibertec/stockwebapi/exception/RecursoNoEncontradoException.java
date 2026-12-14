package pe.edu.cibertec.stockwebapi.exception;

// Se responde con 404
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
