package sdis.utils;

import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Estructura de datos auxiliar que implementa un {@code ConcurrentHashMap<K, Queue<T>>},
 * permitiendo almacenar múltiples valores (en forma de colas) asociados a una misma clave.
 *
 * <p>Ideal para gestionar colas de mensajes por clave de forma segura en entornos concurrentes.</p>
 *
 * @param <K> Tipo de la clave.
 * @param <T> Tipo de los elementos almacenados en la cola asociada a cada clave.
 */
public class MultiMap<K, T> {

    /** Mapa concurrente que asocia una clave a una cola de elementos */
    private final ConcurrentHashMap<K, ConcurrentLinkedQueue<T>> map = new ConcurrentHashMap<>();

    /**
     * Agrega un valor al final de la cola asociada a la clave dada.
     * Si la clave no existe, se crea una nueva cola.
     *
     * @param clave Clave bajo la cual se agregará el valor.
     * @param valor Valor a agregar en la cola.
     */
    public void push(K clave, T valor) {
        Queue<T> cola = map.get(clave);
        if (cola == null) {
            ConcurrentLinkedQueue<T> nueva = new ConcurrentLinkedQueue<>();
            ConcurrentLinkedQueue<T> previa = map.putIfAbsent(clave, nueva);
            cola = (previa == null) ? nueva : previa;
        }
        cola.add(valor);
    }

    /**
     * Extrae y elimina el primer valor de la cola asociada a la clave especificada.
     * Si la clave no existe o la cola está vacía, devuelve {@code null}.
     *
     * @param clave Clave de la cola de la cual se desea extraer un valor.
     * @return El primer elemento de la cola, o {@code null} si no hay elementos.
     */
    public T pop(K clave) {
        ConcurrentLinkedQueue<T> cola = map.get(clave);
        return (cola != null) ? cola.poll() : null;
    }

    /**
     * Devuelve el mapa de claves y sus respectivas colas.
     *
     * @return Mapa con todas las claves y sus colas de elementos.
     */
    public ConcurrentHashMap<K, ConcurrentLinkedQueue<T>> getMapa() {
        return map;
    }
}
