package sdis.brokermsg.rmi.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interfaz remota que extiende las funcionalidades de un usuario normal
 * con operaciones exclusivas para administradores del sistema.
 */
public interface BrokerAdmMsg extends Remote, BrokerMsg {

    /**
     * Consulta el primer mensaje de la cola DEFAULT sin eliminarlo.
     *
     * @param token Token de autenticación del administrador.
     * @return El primer mensaje o null si la cola está vacía o no existe.
     * @throws NotAuthException si el token de la sesión no tiene permisos para realizar la operación.
     * @throws RemoteException Si ocurre un error en la comunicación remota.
     */
    String peekQ(String token) throws RemoteException, NotAuthException;

    /**
     * Consulta el primer mensaje de una cola específica sin eliminarlo.
     *
     * @param token Token de autenticación del administrador.
     * @param cola Nombre de la cola.
     * @return El primer mensaje o null si la cola está vacía o no existe.
     * @throws NotAuthException si el token de la sesión no tiene permisos para realizar la operación.
     * @throws RemoteException Si ocurre un error en la comunicación remota.
     */
    String peekQ(String token, String cola) throws RemoteException, NotAuthException;

    /**
     * Elimina completamente una cola si existe.
     *
     * @param token Token de autenticación del administrador.
     * @param cola Nombre de la cola.
     * @return "DELETED" si se eliminó correctamente, "EMPTY" si no existía.
     * @throws NotAuthException si el token de la sesión no tiene permisos para realizar la operación.
     * @throws RemoteException Si ocurre un error en la comunicación remota.
     */
    String deleteQ(String token, String cola) throws RemoteException, NotAuthException;

    /**
     * Obtiene el listado de todas las colas existentes en el sistema.
     *
     * @param token Token de autenticación del administrador.
     * @return Un String con los nombres de las colas separados por comas.
     * @throws NotAuthException si el token de la sesión no tiene permisos para realizar la operación.
     * @throws RemoteException Si ocurre un error en la comunicación remota.
     */
    String getQueueList(String token) throws RemoteException, NotAuthException;
}
