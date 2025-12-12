package sdis.brokermsg.rmi.common;

/**
 * Excepción que indica que el usuario no está autenticado o no tiene permisos
 * suficientes para ejecutar una determinada operación.
 *
 * Esta excepción es utilizada para operaciones que requieren sesión activa
 * o privilegios de administrador.
 */
public class NotAuthException extends RuntimeException {

    /**
     * Constructor por defecto de la excepción.
     */
    public NotAuthException() {
        super("Operación no autorizada. El usuario no está autenticado o no tiene permisos.");
    }

    /**
     * Constructor con mensaje personalizado.
     *
     * @param mensaje Mensaje explicativo de la excepción.
     */
    public NotAuthException(String mensaje) {
        super(mensaje);
    }
}
