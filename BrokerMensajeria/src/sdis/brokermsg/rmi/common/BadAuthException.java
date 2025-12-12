package sdis.brokermsg.rmi.common;

/**
 * Excepción que indica que las credenciales proporcionadas durante el intento de autenticación
 * son incorrectas o no válidas.
 *
 * Esta excepción se lanza desde el servidor RMI cuando el cliente proporciona un usuario
 * o contraseña no registrados.
 */
public class BadAuthException extends Exception {

  /**
   * Constructor por defecto de la excepción.
   */
  public BadAuthException() {
    super("Credenciales incorrectas.");
  }

  /**
   * Constructor con mensaje personalizado.
   *
   * @param mensaje Mensaje explicativo de la excepción.
   */
  public BadAuthException(String mensaje) {
    super(mensaje);
  }
}
