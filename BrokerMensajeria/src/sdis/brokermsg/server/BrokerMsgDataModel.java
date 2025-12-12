package sdis.brokermsg.server;

import sdis.utils.MultiMap;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Clase que representa el modelo de datos del sistema de mensajería.
 * Gestiona internamente las colas de mensajes identificadas por nombre.
 */
public class BrokerMsgDataModel {

    /** Mapa de colas (nombre de la cola -> cola de mensajes) */
    private final MultiMap<String, String> colas;

    /**
     * Constructor que inicializa la estructura de colas.
     */
    public BrokerMsgDataModel() {
        this.colas = new MultiMap<>();
    }

    /**
     * Añade un mensaje a la cola especificada. Si no existe, la crea.
     *
     * @param cola Nombre de la cola
     * @param mensaje Contenido del mensaje
     */
    public void add2Q(String cola, String mensaje) {
        if (!colas.getMapa().containsKey(cola)) {
            colas.getMapa().put(cola, new ConcurrentLinkedQueue<>());
        }
        colas.getMapa().get(cola).add(mensaje);
    }

    /**
     * Extrae y elimina el mensaje más antiguo de la cola (modo destructivo).
     *
     * @param cola Nombre de la cola
     * @return Primer mensaje o {@code null} si no existe o está vacía
     */
    public String readQ(String cola) {
        if (!colas.getMapa().containsKey(cola)) {
            return null;
        }
        return colas.getMapa().get(cola).poll();
    }

    /**
     * Obtiene el mensaje más antiguo de la cola sin eliminarlo.
     *
     * @param cola Nombre de la cola
     * @return Primer mensaje o {@code null} si no existe o está vacía
     */
    public String peekQ(String cola) {
        if (!colas.getMapa().containsKey(cola)) {
            return null;
        }
        return colas.getMapa().get(cola).peek();
    }

    /**
     * Elimina una cola del sistema.
     *
     * @param cola Nombre de la cola
     * @return "DELETED" si se eliminó correctamente, "EMPTY" si no existía
     */
    public String deleteQ(String cola) {
        if (!colas.getMapa().containsKey(cola)) {
            return "EMPTY";
        }
        colas.getMapa().remove(cola);
        return "DELETED";
    }

    /**
     * Devuelve un listado con los nombres de todas las colas existentes.
     *
     * @return Cadena separada por comas con los nombres de las colas
     */
    public String getQueueList() {
        return String.join(",", colas.getMapa().keySet());
    }

    /**
     * Devuelve la estructura interna que gestiona las colas.
     *
     * @return Objeto {@code MultiMap} con las colas
     */
    public MultiMap<String, String> getColas() {
        return colas;
    }

    /**
     * Devuelve directamente el mapa de colas como estructura clave-valor.
     *
     * @return Mapa de colas de tipo {@code ConcurrentHashMap}
     */
    public ConcurrentHashMap<String, ConcurrentLinkedQueue<String>> getMapa() {
        return colas.getMapa();
    }
}
