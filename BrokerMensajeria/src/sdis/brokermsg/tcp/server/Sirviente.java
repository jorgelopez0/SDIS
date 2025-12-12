package sdis.brokermsg.tcp.server;

import sdis.brokermsg.server.BrokerMsgBusinessLogic;
import sdis.brokermsg.tcp.common.MalMensajeProtocoloException;
import sdis.brokermsg.tcp.common.MensajeProtocolo;
import sdis.brokermsg.tcp.common.Primitiva;
import sdis.brokermsg.tcp.common.Strings;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Clase que representa el hilo de atención a un cliente conectado al servidor.
 * Gestiona la comunicación entre el cliente y el servidor mediante primitivas
 * definidas en el protocolo de mensajería, incluyendo autenticación, gestión
 * de colas y administración.
 */
public class Sirviente implements Runnable {

    /** Socket de comunicación con el cliente */
    private final Socket socket;

    /** Dirección IP del cliente */
    private final String ipCliente;

    /** Lógica de negocio compartida con el resto del sistema */
    private final BrokerMsgBusinessLogic businessLogic;

    /** Estado de bloqueo de IP por intentos fallidos */
    private boolean ipBloqueada;

    /** Token de sesión del usuario autenticado */
    private String token = null;

    /** Nombre del usuario autenticado */
    private String usuarioActual = null;

    /**
     * Constructor del sirviente.
     *
     * @param socket Socket de conexión con el cliente.
     * @param businessLogic Lógica de negocio compartida.
     */
    public Sirviente(Socket socket, BrokerMsgBusinessLogic businessLogic) {
        this.socket = socket;
        this.businessLogic = businessLogic;
        this.ipCliente = socket.getInetAddress().toString();
        this.ipBloqueada = ServidorTCP.getBlackListFallos().ipBloqueada(ipCliente);
    }

    /**
     * Método principal del hilo que gestiona la lógica de comunicación con el cliente.
     * Responde a primitivas como autenticación, envío/lectura de mensajes,
     * administración de colas y cierre de sesión.
     */
    @Override
    public void run() {
        try (ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {

            ServidorTCP.addHilosOcupados();
            salida.writeObject(new MensajeProtocolo(Primitiva.INFO, Strings.MSG_BIENVENIDA));

            while (true) {
                MensajeProtocolo mensaje = (MensajeProtocolo) entrada.readObject();
                String idCola = mensaje.getIdCola();
                String mensajeTexto = mensaje.getMensaje();

                switch (mensaje.getPrimitiva()) {

                    case XAUTH:
                        // Proceso de autenticación: validación + asignación del token de sesión
                        synchronized (businessLogic.getUserManager().getCredenciales()) {
                            ipBloqueada = ServidorTCP.getBlackListFallos().ipBloqueada(ipCliente);
                            if(ipBloqueada){
                                salida.writeObject(new MensajeProtocolo(Primitiva.ERROR, Strings.IPBloqueadaMSG));
                                break;
                            }
                            String tmp=businessLogic.conectar(idCola,mensajeTexto);
                            if(tmp==null){
                                ServidorTCP.registrarFallo(ipCliente);
                                salida.writeObject(new MensajeProtocolo(Primitiva.NOTAUTH, null, Strings.CredencialesIncorrectasMSG));
                                break;
                            }
                            if (token != null) businessLogic.desconectar(token);
                            token = tmp;
                            usuarioActual = idCola;
                            salida.writeObject(new MensajeProtocolo(Primitiva.XAUTH, token, Strings.SesionIniciadaMSG));
                        }
                        break;

                    case ADDMSG:
                        // Añadir un mensaje a la cola. Solo admin puede crear nuevas colas.
                        synchronized (businessLogic.getDataModel().getColas().getMapa()){
                            try{
                                boolean nuevaCola=businessLogic.add2Q(token,idCola,mensajeTexto);
                                ServidorTCP.addMsgPushed();
                                salida.writeObject(new MensajeProtocolo(
                                        Primitiva.ADDED,
                                        nuevaCola ? Strings.MSGAddNewQueueMSG : Strings.MSGAddOldQueueMSG
                                ));
                            }catch (IllegalArgumentException e){
                                if(e.getMessage().equals("Token inválido")){
                                    salida.writeObject(new MensajeProtocolo(Primitiva.NOTAUTH, Strings.NoConexionMSG));
                                }else{
                                    salida.writeObject(new MensajeProtocolo(Primitiva.NOTAUTH, Strings.NoAdminMSG));
                                }
                            }
                        }
                        break;
                        /*
                        try {
                            boolean nuevaCola;
                            synchronized (businessLogic.getDataModel().getColas().getMapa()) {
                                nuevaCola = businessLogic.getDataModel().getColas().getMapa()
                                        .putIfAbsent(idCola, new ConcurrentLinkedQueue<>()) == null;

                                if (nuevaCola && !businessLogic.esAdmin(token)) {
                                    businessLogic.getDataModel().getColas().getMapa().remove(idCola);
                                    salida.writeObject(new MensajeProtocolo(Primitiva.NOTAUTH, Strings.NoAdminMSG));
                                    break;
                                }

                                businessLogic.add2Q(token, idCola, mensajeTexto);
                            }

                            ServidorTCP.addMsgPushed();
                            salida.writeObject(new MensajeProtocolo(
                                    Primitiva.ADDED,
                                    nuevaCola ? Strings.MSGAddNewQueueMSG : Strings.MSGAddOldQueueMSG
                            ));
                        } catch (IllegalArgumentException e) {
                            salida.writeObject(new MensajeProtocolo(Primitiva.NOTAUTH, Strings.NoConexionMSG));
                        }
                        break;*/


                    case READQ:
                        // Leer el mensaje más antiguo de una cola
                        try {
                            String msg;
                            synchronized (businessLogic.getDataModel().getColas().getMapa()) {
                                msg = businessLogic.readQ(token, idCola);
                            }
                            if (msg == null) {
                                salida.writeObject(new MensajeProtocolo(Primitiva.EMPTY, Strings.EmptyMSG));
                            } else {
                                salida.writeObject(new MensajeProtocolo(Primitiva.MSG, msg));
                                ServidorTCP.addMsgPulled();
                            }
                        } catch (IllegalArgumentException e) {
                            salida.writeObject(new MensajeProtocolo(Primitiva.NOTAUTH, Strings.NoConexionMSG));
                        }
                        break;

                    case DELETEQ:
                        // Eliminar una cola (requiere permisos de admin)
                        try {
                            if (businessLogic.deleteQ(token, idCola).equals("EMPTY")) {
                                salida.writeObject(new MensajeProtocolo(Primitiva.EMPTY,Strings.EmptyMSG));
                            }else{
                                salida.writeObject(new MensajeProtocolo(Primitiva.DELETED,Strings.DeletedQueueMSG));
                            }
                        } catch (IllegalArgumentException e) {
                            if(e.getMessage().equals("Token inválido")){
                                salida.writeObject(new MensajeProtocolo(Primitiva.NOTAUTH, Strings.NoConexionMSG));
                            }else{
                                salida.writeObject(new MensajeProtocolo(Primitiva.NOTAUTH, Strings.NoAdminMSG));
                            }
                        }
                        break;

                    case STATE:
                        // Consultar estado del servidor (requiere admin)
                            if (!businessLogic.esAdmin(token)){
                                salida.writeObject(new MensajeProtocolo(Primitiva.NOTAUTH, Strings.NoAdminMSG));
                            }else{
                                salida.writeObject(new MensajeProtocolo(Primitiva.STATE, getEstadoServidor()));
                            }
                        break;

                    case EXIT:
                        // Finaliza la sesión del cliente
                        return;

                    case BADCODE:
                        // Código de operación malformado o inválido
                        System.out.println("Sirviente: " + Strings.PrimitivaErrorMSG);
                        break;

                    default:
                        salida.writeObject(new MensajeProtocolo(Primitiva.BADCODE, Strings.PrimitivaErrorMSG));
                }

                salida.flush();
            }

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error en sirviente: " + e.getMessage());
        } catch (MalMensajeProtocoloException e) {
            System.out.println("Error al crear MensajeProtocolo");
        } finally {
            int conexionesRestantes = ServidorTCP.getBlackListConexiones().reducirContador(ipCliente);
            System.out.println("[BM] (connections) for IP " + ipCliente + " = " + conexionesRestantes);
            ServidorTCP.subHilosOcupados();

            if (token != null) {
                try {
                    businessLogic.desconectar(token);
                } catch (IllegalArgumentException ignored) {}
            }

            if (usuarioActual != null) {
                System.out.println("Cliente desconectado: " + usuarioActual);
            } else {
                System.out.println("Cliente desconectado: Desconocido");
            }

            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("Error cerrando conexión: " + e.getMessage());
            }
        }
    }

    /**
     * Devuelve una cadena con el estado actual del servidor:
     * número de hilos, mensajes enviados y recibidos.
     */
    private String getEstadoServidor() {
        return "Hilos máximos -> " + ServidorTCP.getMaxThreads() + "\n" +
                "Hilos ocupados -> " + ServidorTCP.getHilosOcupados() + "\n" +
                "Pushed Msg -> " + ServidorTCP.getMsgPushed() + "\n" +
                "Pulled Msg -> " + ServidorTCP.getMsgPulled() + "\n";
    }
}
