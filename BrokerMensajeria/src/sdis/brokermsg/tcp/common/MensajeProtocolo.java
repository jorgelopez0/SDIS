package sdis.brokermsg.tcp.common;

import java.io.Serializable;

/**
 * Clase que representa un mensaje en el protocolo de comunicación entre cliente y servidor.
 * <p>
 * Cada mensaje contiene una {@link Primitiva} que indica la acción a ejecutar,
 * y opcionalmente un identificador de cola y un mensaje asociado.
 * </p>
 *
 * <p>Esta clase es utilizada para serializar y deserializar mensajes entre procesos remotos.</p>
 */
public class MensajeProtocolo implements Serializable {

    /** Primitiva que representa la acción del mensaje (por ejemplo: ADDMSG, XAUTH, etc.) */
    private final Primitiva primitiva;

    /** Identificador de la cola de mensajes sobre la que se opera (si aplica) */
    private final String idCola;

    /** Contenido textual del mensaje (si aplica) */
    private final String mensaje;

    /**
     * Crea un nuevo objeto {@code MensajeProtocolo} con una primitiva, un identificador de cola y un mensaje.
     *
     * @param primitiva Tipo de acción del protocolo. No puede ser {@code null}.
     * @param idCola    Identificador de la cola asociada al mensaje (puede ser {@code null} según la primitiva).
     * @param mensaje   Contenido del mensaje asociado (puede ser {@code null}).
     * @throws MalMensajeProtocoloException si la primitiva requiere una cola y {@code idCola} es nulo o vacío.
     */
    public MensajeProtocolo(Primitiva primitiva, String idCola, String mensaje)
            throws MalMensajeProtocoloException {
        if (primitiva == null) {
            throw new MalMensajeProtocoloException("La primitiva no puede ser null.");
        }
        if (requiereMensaje(primitiva) && (mensaje == null || mensaje.isEmpty())){
            throw new MalMensajeProtocoloException("La primitiva " + primitiva + " requiere un mensaje válido.");
        }
        if (requiereCola(primitiva) && (idCola == null || idCola.isEmpty())) {
            throw new MalMensajeProtocoloException("La primitiva " + primitiva + " requiere un idCola válido.");
        }
        this.primitiva = primitiva;
        this.idCola = idCola;
        this.mensaje = mensaje;
    }

    /**
     * Crea un nuevo objeto {@code MensajeProtocolo} con una primitiva.
     * El identificador de cola y el contenido del mensaje serán {@code null}.
     *
     * @param primitiva Tipo de acción del protocolo.
     * @throws MalMensajeProtocoloException si la primitiva requiere una cola.
     */
    public MensajeProtocolo(Primitiva primitiva) throws MalMensajeProtocoloException {
        this(primitiva, null, null);
    }

    /**
     * Crea un nuevo objeto {@code MensajeProtocolo} con una primitiva y un mensaje.
     * El identificador de cola será {@code null}.
     *
     * @param primitiva Tipo de acción del protocolo.
     * @param mensaje   Contenido del mensaje.
     * @throws MalMensajeProtocoloException si la primitiva requiere una cola.
     */
    public MensajeProtocolo(Primitiva primitiva, String mensaje) throws MalMensajeProtocoloException {
        this(primitiva, null, mensaje);
    }

    /**
     * Devuelve la primitiva asociada a este mensaje.
     *
     * @return La primitiva (acción del protocolo).
     */
    public Primitiva getPrimitiva() {
        return primitiva;
    }

    /**
     * Devuelve el identificador de cola asociado, si aplica.
     *
     * @return El nombre de la cola o {@code null} si no aplica.
     */
    public String getIdCola() {
        return idCola;
    }

    /**
     * Devuelve el contenido del mensaje.
     *
     * @return El mensaje textual o {@code null} si no aplica.
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Representación textual del mensaje, útil para depuración.
     *
     * @return Cadena con la estructura del mensaje.
     */
    @Override
    public String toString() {
        return "MensajeProtocolo{" +
                "primitiva=" + primitiva +
                ", idCola='" + idCola + '\'' +
                ", mensaje='" + mensaje + '\'' +
                '}';
    }

    /**
     * Determina si una primitiva requiere que el identificador de cola no sea nulo.
     *
     * @param primitiva Primitiva a evaluar.
     * @return {@code true} si la primitiva requiere un idCola, {@code false} en caso contrario.
     */
    private boolean requiereCola(Primitiva primitiva) {
        return primitiva == Primitiva.ADDMSG ||
                primitiva == Primitiva.READQ ||
                primitiva == Primitiva.DELETEQ;
    }
    /**
     * Determina si una primitiva requiere que el apartado de mensaje no sea nulo.
     *
     * @param primitiva Primitiva a evaluar.
     * @return {@code true} si la primitiva requiere un mensaje, {@code false} en caso contrario.
     */
    private boolean requiereMensaje(Primitiva primitiva) {
        return primitiva == Primitiva.ADDMSG;
    }
}
