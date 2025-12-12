package sdis.brokermsg.tcp.server;

import sdis.brokermsg.server.BrokerMsgBusinessLogic;
import sdis.brokermsg.tcp.common.MensajeProtocolo;
import sdis.brokermsg.tcp.common.Primitiva;
import sdis.brokermsg.tcp.common.Strings;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Clase principal del servidor del sistema de mensajería.
 * Controla las conexiones de los clientes, gestiona la autenticación,
 * controla la blacklist de IP y coordina los hilos encargados de
 * la atención a cada cliente (Sirvientes).
 */
public class ServidorTCP {

    /** Puerto por el que escucha el servidor */
    private static final int PUERTO = 2000;

    /** Número máximo de hilos que se ejecutan simultáneamente */
    private static final int MAX_THREADS = 5;

    /** Gestor de blacklist para intentos de login fallidos */
    private static final BlackListManager blackListFallos = new BlackListManager(2);

    /** Gestor de blacklist para conexiones simultáneas */
    private static final BlackListManager blackListConexiones = new BlackListManager(3);

    /** Contador de hilos activos */
    private static final AtomicInteger hilosOcupados = new AtomicInteger(0);

    /** Contador de mensajes enviados (push) */
    private static final AtomicInteger msgPushed = new AtomicInteger(0);

    /** Contador de mensajes leídos (pull) */
    private static final AtomicInteger msgPulled = new AtomicInteger(0);

    /** Logica de negocio **/
    private final BrokerMsgBusinessLogic businessLogic;

    /** Señal para cerrar el servidor **/
    private boolean shutdown=false;

    /**
     * Constructor del servidor TCP.
     *
     * @param businessLogic Logica de negocio compartida.
     */
    public ServidorTCP(BrokerMsgBusinessLogic businessLogic) {
        this.businessLogic = businessLogic;
    }

    /**
     * Punto de entrada principal del servidor.
     * Espera conexiones de clientes y lanza un nuevo hilo (Sirviente) por cada conexión válida.
     */
    public void iniciar() {
        ExecutorService executor = Executors.newFixedThreadPool(MAX_THREADS);

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("ServidorTCP iniciado en el puerto " + PUERTO);

            while (!shutdown) {
                System.out.println("----ServidorTCP en espera----");
                Socket socket = serverSocket.accept();
                String IP = socket.getInetAddress().toString();

                blackListConexiones.aumentarContador(IP);

                // Verificación de IP bloqueada
                if (blackListConexiones.ipBloqueada(IP)) {
                    try (ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
                         ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {

                        salida.writeObject(new MensajeProtocolo(
                                Primitiva.ERROR, Strings.CapacidadMaximaMSG));
                        salida.flush();

                        // Espera confirmación del cliente antes de cerrar
                        if (((MensajeProtocolo) entrada.readObject())
                                .getPrimitiva().equals(Primitiva.ERROR_OK)) {
                            socket.close();
                        }

                    } catch (Exception e) {
                        System.out.println("Error al cerrar conexión de IP bloqueada");
                    }
                    continue;
                }

                System.out.println("[BM] (connections) for IP " + IP + " = " + blackListConexiones.getIntentos().get(IP));
                executor.execute(new Sirviente(socket, businessLogic));
            }

        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }

        executor.shutdown();
    }

    /**
     * @return Gestor de blacklist para intentos de login fallidos.
     */
    public static BlackListManager getBlackListFallos() {
        return blackListFallos;
    }

    /**
     * @return Gestor de blacklist para conexiones simultáneas.
     */
    public static BlackListManager getBlackListConexiones() {
        return blackListConexiones;
    }

    /**
     * @return Número actual de hilos ocupados.
     */
    public static int getHilosOcupados() {
        return hilosOcupados.get();
    }

    /** Incrementa el contador de hilos ocupados en uno. */
    public static void addHilosOcupados() {
        hilosOcupados.incrementAndGet();
    }

    /** Decrementa el contador de hilos ocupados si es mayor que cero. */
    public static void subHilosOcupados() {
        if (hilosOcupados.get() > 0) {
            hilosOcupados.decrementAndGet();
        }
    }

    /**
     * @return Número máximo de hilos permitidos.
     */
    public static int getMaxThreads() {
        return MAX_THREADS;
    }

    /**
     * @return Número de mensajes añadidos a las colas.
     */
    public static int getMsgPushed() {
        return msgPushed.get();
    }

    /** Incrementa el contador de mensajes añadidos. */
    public static void addMsgPushed() {
        msgPushed.incrementAndGet();
    }

    /**
     * @return Número de mensajes leídos de las colas.
     */
    public static int getMsgPulled() {
        return msgPulled.get();
    }

    /** Incrementa el contador de mensajes leídos. */
    public static void addMsgPulled() {
        msgPulled.incrementAndGet();
    }

    /**
     * Registra un fallo de login y muestra el contador actualizado.
     *
     * @param ipCliente IP del cliente que falló en el login.
     */
    public static void registrarFallo(String ipCliente) {
        int contador = blackListFallos.aumentarContador(ipCliente);
        System.out.println("[BM] (login fails) for IP " + ipCliente + " = " + contador);
    }

    /**
     * Solicita el apagado del servidor (se cerrará tras la siguiente iteración).
     */
    public void apagar(){
        this.shutdown=true;
    }
}
