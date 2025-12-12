package sdis.brokermsg.rmi.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interfaz remota para gestionar autenticación de usuarios mediante tokens.
 * Proporciona métodos para iniciar sesión y validar tokens en llamadas futuras.
 */
public interface Authenticator extends Remote {

    /**
     * Autentica al usuario con nombre y contraseña, y devuelve un token si tiene éxito.
     * En caso contrario, lanza una excepción.
     *
     * @param usuario Nombre del usuario.
     * @param password Contraseña del usuario.
     * @return Token de sesión válido.
     * @throws BadAuthException Si las credenciales son incorrectas.
     * @throws RemoteException Si ocurre un error en la comunicación RMI.
     */
    String connect(String usuario, String password) throws RemoteException, BadAuthException;

    /**
     * Verifica si el token proporcionado es válido y está activo.
     *
     * @param token Token de sesión a comprobar.
     * @throws NotAuthException Si el token es inválido o ha expirado.
     * @throws RemoteException Si ocurre un error de comunicación RMI.
     */
    void checkToken(String token) throws RemoteException, NotAuthException;
}
