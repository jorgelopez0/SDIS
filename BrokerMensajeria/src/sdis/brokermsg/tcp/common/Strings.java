package sdis.brokermsg.tcp.common;

/**
 * Clase que centraliza todos los mensajes constantes utilizados por el servidor y el cliente
 * en el sistema de mensajería. Esto permite una fácil modificación de los textos y
 * una mejor organización del código.
 */
public class Strings {

    /** Mensaje de error cuando una IP ha sido bloqueada por demasiados intentos fallidos de login. */
    public static final String IPBloqueadaMSG = "Err Max Number of login attempts reached.";

    /** Mensaje de éxito tras un login correcto. */
    public static final String SesionIniciadaMSG = "User successfully logged";

    /** Mensaje de error cuando las credenciales no coinciden. */
    public static final String CredencialesIncorrectasMSG = "Err 401 ~ Credentials DO NOT MATCH. Try again";

    /** Mensaje de error cuando se supera el número máximo de conexiones permitidas por IP. */
    public static final String CapacidadMaximaMSG = "Err Max Number of connections reached.";

    /** Mensaje cuando se intenta usar un comando sin estar autenticado. */
    public static final String NoConexionMSG = "User login is required";

    /** Mensaje cuando un usuario no tiene privilegios de administrador. */
    public static final String NoAdminMSG = "NO ADMIN";

    /** Mensaje al agregar un mensaje a una nueva cola (creada automáticamente). */
    public static final String MSGAddNewQueueMSG = "Se ha mandado un nuevo mensaje creando una nueva cola";

    /** Mensaje al agregar un mensaje a una cola ya existente. */
    public static final String MSGAddOldQueueMSG = "Se ha mandado un nuevo mensaje en una cola existente";

    /** Mensaje cuando se recibe un comando no reconocido por el protocolo. */
    public static final String PrimitivaErrorMSG = "No se reconoce el comando";

    /** Mensaje de éxito tras eliminar una cola. */
    public static final String DeletedQueueMSG = "La cola ha sido borrada con éxito";

    /** Mensaje cuando se intenta leer una cola vacía o inexistente. */
    public static final String EmptyMSG = "La cola está vacía o no se encuentra";

    /** Mensaje de bienvenida del servidor */
    public static final String MSG_BIENVENIDA="Welcome, please type your credentials to █LOG in";
}
