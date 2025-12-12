package sdis.brokermsg.server;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Clase que encapsula la lógica de negocio del sistema de mensajería broker.
 * Se encarga de mediar entre la gestión de usuarios (autenticación, permisos)
 * y la gestión de colas de mensajes.
 */
public class BrokerMsgBusinessLogic {

    /** Gestor de usuarios (autenticación y permisos) */
    private final UserManager userManager;

    /** Modelo de datos que contiene las colas de mensajes */
    private final BrokerMsgDataModel dataModel;

    /**
     * Constructor que inicializa la lógica de negocio con un gestor de usuarios y un modelo de datos.
     *
     * @param userManager Gestor de usuarios
     * @param dataModel Modelo de colas de mensajes
     */
    public BrokerMsgBusinessLogic(UserManager userManager, BrokerMsgDataModel dataModel) throws Exception {
        this.userManager = userManager;
        this.dataModel = dataModel;
        dataModel.add2Q("DEFAULT","MSGConstructor");
        if(!dataModel.readQ("DEFAULT").equals("MSGConstructor")){
            throw new Exception("Error en el constructor de las colas");
        }
    }

    // ==========================================================
    // Autenticación y sesiones
    // ==========================================================

    /**
     * Intenta autenticar al usuario y generar un token de sesión si las credenciales son válidas.
     *
     * @param usuario Nombre de usuario
     * @param password Contraseña
     * @return Token de sesión generado, o {@code null} si las credenciales no son válidas
     */
    public String conectar(String usuario, String password) {
        if (userManager.validarCredenciales(usuario, password)) {
            boolean esAdmin = userManager.esAdmin(usuario);
            return userManager.crearSesion(esAdmin);
        }
        return null;
    }

    /**
     * Finaliza una sesión autenticada eliminando el token.
     *
     * @param token Token de sesión
     * @throws IllegalArgumentException si el token no es válido
     */
    public void desconectar(String token) {
        if (!esTokenValido(token)) throw new IllegalArgumentException("Token inválido");
        userManager.desconectar(token);
    }

    /**
     * Verifica si un token corresponde a una sesión activa.
     *
     * @param token Token de sesión
     * @return {@code true} si el token es válido, {@code false} en caso contrario
     */
    public boolean esTokenValido(String token) {
        return userManager.esTokenValido(token);
    }

    /**
     * Verifica si el token corresponde a un usuario administrador.
     *
     * @param token Token de sesión
     * @return {@code true} si es administrador
     * @throws IllegalArgumentException si el token no es válido
     */
    public boolean esAdmin(String token) {
        if (!esTokenValido(token)) throw new IllegalArgumentException("Token inválido");
        return userManager.esAdminToken(token);
    }

    // ==========================================================
    // Operaciones sobre colas
    // ==========================================================

    /**
     * Añade un mensaje a la cola por defecto ("DEFAULT").
     *
     * @param token Token de sesión
     * @param mensaje Contenido del mensaje
     */
    public void add2Q(String token, String mensaje) {
        add2Q(token, "DEFAULT", mensaje);
    }

    /**
     * Añade un mensaje a una cola específica. Si la cola no existe, solo se puede crear si el usuario es admin.
     *
     * @param token Token de sesión
     * @param cola Nombre de la cola
     * @param mensaje Contenido del mensaje
     * @return {@code true} si se ha creado una nueva cola
     * @throws IllegalArgumentException si el token es inválido o no tiene permisos para crear la cola
     */
    public boolean add2Q(String token, String cola, String mensaje) {
        if (!esTokenValido(token)) throw new IllegalArgumentException("Token inválido");

        boolean colaExiste = dataModel.getColas().getMapa().containsKey(cola);
        if (!colaExiste && !userManager.esAdminToken(token)) {
            throw new IllegalArgumentException("Permisos insuficientes para crear la cola");
        }

        dataModel.add2Q(cola, mensaje);
        return !colaExiste;
    }

    /**
     * Extrae un mensaje de la cola por defecto ("DEFAULT").
     *
     * @param token Token de sesión
     * @return Mensaje extraído o {@code null} si no hay mensajes o la cola no existe
     */
    public String readQ(String token) {
        return readQ(token, "DEFAULT");
    }

    /**
     * Extrae un mensaje de una cola específica (modo destructivo).
     *
     * @param token Token de sesión
     * @param cola Nombre de la cola
     * @return Mensaje extraído o {@code null} si no hay mensajes o la cola no existe
     * @throws IllegalArgumentException si el token es inválido
     */
    public String readQ(String token, String cola) {
        if (!esTokenValido(token)) throw new IllegalArgumentException("Token inválido");
        return dataModel.readQ(cola);
    }

    /**
     * Lee el primer mensaje de la cola por defecto sin eliminarlo.
     *
     * @param token Token de sesión
     * @return Mensaje o {@code null} si está vacía o no existe
     */
    public String peekQ(String token) {
        return peekQ(token, "DEFAULT");
    }

    /**
     * Lee el primer mensaje de una cola sin eliminarlo (solo admin).
     *
     * @param token Token de sesión
     * @param cola Nombre de la cola
     * @return Mensaje o {@code null} si está vacía o no existe
     * @throws IllegalArgumentException si el token no es válido o no es admin
     */
    public String peekQ(String token, String cola) {
        if (!esTokenValido(token)) throw new IllegalArgumentException("Token inválido");
        if (!userManager.esAdminToken(token)) throw new IllegalArgumentException("Permisos insuficientes");
        return dataModel.peekQ(cola);
    }

    /**
     * Elimina una cola del sistema (solo admin).
     *
     * @param token Token de sesión
     * @param cola Nombre de la cola
     * @return Mensaje indicando si se ha eliminado o estaba vacía
     * @throws IllegalArgumentException si el token no es válido o no es admin
     */
    public String deleteQ(String token, String cola) {
        if (!esTokenValido(token)) throw new IllegalArgumentException("Token inválido");
        if (!userManager.esAdminToken(token)) throw new IllegalArgumentException("Permisos insuficientes");
        if (cola.equals("DEFAULT")) throw new IllegalArgumentException("No se puede eliminar la cola DEFAULT");
        return dataModel.deleteQ(cola);
    }

    /**
     * Devuelve una lista con los nombres de todas las colas disponibles (solo admin).
     *
     * @param token Token de sesión
     * @return Lista de colas como cadena de texto
     * @throws IllegalArgumentException si el token no es válido o no es admin
     */
    public String getQueueList(String token) {
        if (!esTokenValido(token)) throw new IllegalArgumentException("Token inválido");
        if (!userManager.esAdminToken(token)) throw new IllegalArgumentException("Permisos insuficientes");
        return dataModel.getQueueList();
    }

    /**
     * Devuelve el gestor de usuarios subyacente.
     *
     * @return UserManager usado por la lógica de negocio
     */
    public UserManager getUserManager() {
        return userManager;
    }

    /**
     * Devuelve el modelo de datos subyacente.
     *
     * @return BrokerMsgDataModel usado por la lógica de negocio
     */
    public BrokerMsgDataModel getDataModel() {
        return dataModel;
    }

    /**
     * Devuelve el mapa de colas de mensajes.
     *
     * @return Mapa con nombres de cola como claves y colas de mensajes como valores
     */
    public ConcurrentHashMap<String, ConcurrentLinkedQueue<String>> getMapa() {
        return dataModel.getColas().getMapa();
    }
}
