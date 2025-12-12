package sdis.brokermsg.tcp.server;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Clase que gestiona listas negras (blacklist) por IP, permitiendo registrar
 * intentos (como conexiones o fallos de autenticación) y bloquear IPs que superen
 * un número máximo de intentos configurado.
 */
public class BlackListManager {
    /** Mapa que almacena el número de intentos por cada IP */
    private final ConcurrentHashMap<String, Integer> intentos = new ConcurrentHashMap<>();

    /** Número máximo de intentos permitidos antes de bloquear una IP */
    private final int maxIntentos;

    /**
     * Constructor de la clase.
     *
     * @param maxIntentos Número máximo de intentos permitidos antes de bloquear una IP.
     */
    public BlackListManager(int maxIntentos) {
        this.maxIntentos = maxIntentos;
    }

    /**
     * Aumenta el contador de intentos para una IP. Si no existe, lo inicializa en 1.
     *
     * @param ip IP del cliente.
     * @return El nuevo número de intentos registrados para esa IP.
     */
    public int aumentarContador(String ip) {
        return intentos.compute(ip, (k, v) -> (v == null) ? 1 : v + 1);
    }

    /**
     * Obtiene el mapa completo de intentos por IP.
     *
     * @return Mapa de intentos registrados.
     */
    public ConcurrentHashMap<String, Integer> getIntentos(){
        return intentos;
    }

    /**
     * Verifica si una IP ha sido bloqueada por exceder el número máximo de intentos.
     *
     * @param ip IP del cliente.
     * @return {@code true} si la IP está bloqueada, {@code false} en caso contrario.
     */
    public boolean ipBloqueada(String ip) {
        return intentos.getOrDefault(ip, 0) > maxIntentos;
    }

    /**
     * Reduce el contador de intentos de una IP. Si el contador llega a 0, elimina la IP del mapa.
     *
     * @param ip IP del cliente.
     * @return El nuevo número de intentos (o 0 si fue eliminado).
     */
    public int reducirContador(String ip) {
        return intentos.computeIfPresent(ip, (k, v) -> (v > 1) ? v - 1 : null) != null
                ? intentos.getOrDefault(ip, 0)
                : 0;
    }
}
