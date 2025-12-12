package sdis.brokermsg.tcp.common;

/**
 * Excepción que se lanza cuando se intenta construir un objeto
 * {@link MensajeProtocolo} con parámetros inválidos o incoherentes.
 */
public class MalMensajeProtocoloException extends Exception {

    /**
     * Constructor por defecto sin mensaje.
     */
    public MalMensajeProtocoloException() {
        super("El mensaje del protocolo es inválido o está mal formado.");
    }

    /**
     * Constructor con mensaje personalizado.
     *
     * @param mensaje Mensaje que describe el error.
     */
    public MalMensajeProtocoloException(String mensaje) {
        super(mensaje);
    }
}
