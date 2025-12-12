package sdis.brokermsg.server;

import sdis.utils.Digest;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Clase encargada de gestionar usuarios y sesiones mediante tokens.
 * Permite verificar credenciales, crear sesiones y validar privilegios.
 */
public class UserManager {

    /** Mapa de credenciales de usuario (usuario -> contraseña) */
    private final ConcurrentHashMap<String, String> credenciales;

    /** Mapa de sesiones activas (token -> ¿es admin?) */
    private final ConcurrentHashMap<String, Boolean> tokenEsAdmin;

    /** Utilidad para generar hashes únicos como tokens */
    private final Digest digest;

    /**
     * Constructor que inicializa las estructuras y carga las credenciales predefinidas.
     */
    public UserManager() {
        this.credenciales = new ConcurrentHashMap<>();
        this.tokenEsAdmin = new ConcurrentHashMap<>();
        this.digest = new Digest("SHA-256");
        cargarCredenciales();
    }

    /**
     * Verifica si un usuario y contraseña coinciden con las almacenadas.
     *
     * @param usuario Nombre del usuario
     * @param password Contraseña
     * @return {@code true} si son válidas, {@code false} en caso contrario
     */
    public boolean validarCredenciales(String usuario, String password) {
        return credenciales.containsKey(usuario) &&
                credenciales.get(usuario).equals(password);
    }

    /**
     * Determina si un nombre de usuario pertenece a un administrador.
     *
     * @param usuario Nombre del usuario
     * @return {@code true} si es "admin", {@code false} en otro caso
     */
    public boolean esAdmin(String usuario) {
        return usuario.equals("admin");
    }

    /**
     * Crea una nueva sesión para un usuario autenticado.
     *
     * @param esAdmin Indica si el usuario es administrador
     * @return Token generado para la sesión
     */
    public String crearSesion(boolean esAdmin) {
        String token = digest.generarHash(System.currentTimeMillis() + "-" + Math.random());
        tokenEsAdmin.put(token, esAdmin);
        return token;
    }

    /**
     * Verifica si un token está activo.
     *
     * @param token Token de sesión
     * @return {@code true} si el token está registrado, {@code false} si no
     */
    public boolean esTokenValido(String token) {
        return tokenEsAdmin.containsKey(token);
    }

    /**
     * Verifica si un token pertenece a un usuario con privilegios de administrador.
     *
     * @param token Token de sesión
     * @return {@code true} si tiene permisos de administrador
     */
    public boolean esAdminToken(String token) {
        return tokenEsAdmin.getOrDefault(token, false);
    }

    /**
     * Desconecta una sesión eliminando su token.
     *
     * @param token Token de sesión a eliminar
     */
    public void desconectar(String token) {
        tokenEsAdmin.remove(token);
    }

    /**
     * Carga credenciales fijas de ejemplo al iniciar el sistema.
     */
    private void cargarCredenciales() {
        credenciales.put("usuario1", "pwd1");
        credenciales.put("usuario2", "pwd2");
        credenciales.put("usuario3", "pwd3");
        credenciales.put("admin", "$%&/()=");
    }

    /**
     * Devuelve el mapa de credenciales.
     *
     * @return Mapa de usuarios y contraseñas
     */
    public ConcurrentHashMap<String, String> getCredenciales() {
        return credenciales;
    }
}
