package sdis.brokermsg.tcp.common;

/**
 * Enumeración que define las primitivas de comunicación entre cliente y servidor.
 * Cada valor representa una operación o tipo de mensaje válido dentro del protocolo.
 */
public enum Primitiva {

    /** Mensaje informativo general, como bienvenida o lista de comandos. */
    INFO,

    /** Autenticación exitosa del usuario. */
    XAUTH,

    /** Error de autenticación o falta de permisos. */
    NOTAUTH,

    /** Solicitud para agregar un mensaje a una cola específica. */
    ADDMSG,

    /** Confirmación de que el mensaje ha sido agregado correctamente. */
    ADDED,

    /** Solicitud para leer un mensaje desde una cola. */
    READQ,

    /** Respuesta con un mensaje recuperado desde la cola. */
    MSG,

    /** Indica que la cola está vacía o no existe. */
    EMPTY,

    /** Solicitud para obtener el estado actual del servidor (solo admin). */
    STATE,

    /** Solicitud para eliminar una cola (solo admin). */
    DELETEQ,

    /** Confirmación de que una cola ha sido eliminada. */
    DELETED,

    /** Error genérico no clasificado. */
    ERROR,

    /** Error en el código de protocolo recibido (primitiva desconocida). */
    BADCODE,

    /** Confirmación de que se ha recibido correctamente un mensaje de error (cliente a servidor). */
    ERROR_OK,

    /** Solicitud para cerrar la sesión y desconectarse del servidor. */
    EXIT
}
