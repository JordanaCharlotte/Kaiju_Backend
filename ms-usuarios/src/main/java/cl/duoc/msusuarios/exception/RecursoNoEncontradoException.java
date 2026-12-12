package cl.duoc.msusuarios.exception;

// Se lanza cuando se busca un usuario que no existe (responde 404)
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
