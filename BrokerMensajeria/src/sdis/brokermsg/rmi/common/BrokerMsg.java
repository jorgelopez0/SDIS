package sdis.brokermsg.rmi.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interfaz remota que define las operaciones básicas de un cliente normal
 * en el sistema de mensajería. Incluye métodos para autenticación y
 * operaciones estándar sobre colas.
 */
public interface BrokerMsg extends Remote {

    /**
     * Autentica a un usuario mediante su nombre y contraseña, y devuelve un token de sesión.
     * Este token será necesario para realizar el resto de operaciones remotas.
     *
     * @param usuario Nombre de usuario.
     * @param password Contraseña del usuario.
     * @return Un token de sesión válido si las credenciales son correctas.
     * @throws BadAuthException Si las credenciales son incorrectas.
     * @throws RemoteException Si ocurre un error de comunicación remota.
     */
    String auth(String usuario, String password) throws RemoteException, BadAuthException;


    /**
     * Añade un mensaje a la cola DEFAULT.
     *
     * @param token Token de autenticación del usuario.
     * @param mensaje Mensaje a añadir a la cola.
     * @throws NotAuthException si el token de la sesión no tiene permisos para realizar la operación.
     * @throws RemoteException Si ocurre un error en la comunicación remota.
     */
    void add2Q(String token, String mensaje) throws RemoteException, NotAuthException;

    /**
     * Añade un mensaje a una cola específica.
     * Solo un administrador puede crear nuevas colas.
     *
     * @param token Token de autenticación del usuario.
     * @param cola Nombre de la cola.
     * @param mensaje Mensaje a añadir.
     * @throws NotAuthException si el token de la sesión no tiene permisos para realizar la operación.
     * @throws RemoteException Si ocurre un error en la comunicación remota.
     */
    void add2Q(String token, String cola, String mensaje) throws RemoteException, NotAuthException;

    /**
     * Extrae un mensaje de la cola DEFAULT (modo destructivo).
     *
     * @param token Token de autenticación del usuario.
     * @return El mensaje leído o null si no hay mensajes.
     * @throws NotAuthException si el token de la sesión no tiene permisos para realizar la operación.
     * @throws RemoteException Si ocurre un error en la comunicación remota.
     */
    String readQ(String token) throws RemoteException, NotAuthException;

    /**
     * Extrae un mensaje de una cola específica (modo destructivo).
     *
     * @param token Token de autenticación del usuario.
     * @param cola Nombre de la cola.
     * @return El mensaje leído o null si no hay mensajes.
     * @throws NotAuthException si el token de la sesión no tiene permisos para realizar la operación.
     * @throws RemoteException Si ocurre un error en la comunicación remota.
     */
    String readQ(String token, String cola) throws RemoteException, NotAuthException;
}
