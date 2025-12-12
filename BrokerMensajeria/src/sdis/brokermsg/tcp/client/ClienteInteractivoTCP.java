package sdis.brokermsg.tcp.client;

import sdis.brokermsg.tcp.common.MalMensajeProtocoloException;
import sdis.brokermsg.tcp.common.MensajeProtocolo;
import sdis.brokermsg.tcp.common.Primitiva;
import sdis.brokermsg.tcp.common.Strings;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

/**
 * Cliente interactivo para conectarse al servidor del sistema de mensajería.
 * Permite al usuario autenticarse y ejecutar comandos sobre el servidor como
 * agregar mensajes, leer colas, borrar colas, consultar estado, etc.
 */
public class ClienteInteractivoTCP {

    /**
     * Punto de entrada del cliente.
     * Intenta conectarse al servidor, muestra el mensaje de bienvenida o error,
     * y comienza el bucle de lectura de comandos.
     *
     * @param args Argumentos de línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        final String SERVIDOR = "192.168.167.41";  // Dirección del servidor
        final int PUERTO = 2000;              // Puerto de escucha del servidor

        try {
            // Establece conexión con el servidor
            Socket socket = new Socket(SERVIDOR, PUERTO);
            ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());
            Scanner scanner = new Scanner(System.in);

            // Recibir mensaje inicial del servidor (puede ser INFO o ERROR)
            MensajeProtocolo mensajeInicial = (MensajeProtocolo) entrada.readObject();
            System.out.println(mensajeInicial.getMensaje());

            if (mensajeInicial.getPrimitiva().equals(Primitiva.ERROR)) {
                salida.writeObject(new MensajeProtocolo(Primitiva.ERROR_OK));  // Avisa al servidor que recibió el error
                socket.close();
                return;
            }

            // Bucle de comandos del cliente
            while (true) {
                System.out.print("Comando :");
                String linea = scanner.nextLine().trim();
                String[] partes = linea.split("\\s+", 3);
                String comando = partes[0].toUpperCase();

                MensajeProtocolo mensaje;

                switch (comando) {
                    case "XAUTH":
                        if (partes.length < 3) {
                            System.out.println("Uso: XAUTH <usuario> <contraseña>");
                            continue;
                        }
                        mensaje = new MensajeProtocolo(Primitiva.XAUTH, partes[1], partes[2]);
                        salida.writeObject(mensaje);
                        salida.flush();
                        System.out.println(((MensajeProtocolo) entrada.readObject()).getMensaje());
                        break;

                    case "ADDMSG":
                        if (partes.length < 3) {
                            System.out.println("Uso: ADDMSG <nombre_cola> <mensaje>");
                            continue;
                        }
                        mensaje = new MensajeProtocolo(Primitiva.ADDMSG, partes[1], partes[2]);
                        salida.writeObject(mensaje);
                        salida.flush();
                        System.out.println(((MensajeProtocolo) entrada.readObject()).getMensaje());
                        break;

                    case "READQ":
                    case "DELETEQ":
                        if (partes.length != 2) {
                            System.out.println("Uso: " + comando + " <nombre_cola>");
                            continue;
                        }
                        mensaje = new MensajeProtocolo(Primitiva.valueOf(comando), partes[1], null);
                        salida.writeObject(mensaje);
                        salida.flush();
                        System.out.println(((MensajeProtocolo) entrada.readObject()).getMensaje());
                        break;

                    case "STATE":
                        if (partes.length != 1) {
                            System.out.println("Uso: STATE");
                            continue;
                        }
                        mensaje = new MensajeProtocolo(Primitiva.STATE);
                        salida.writeObject(mensaje);
                        salida.flush();
                        System.out.println(((MensajeProtocolo) entrada.readObject()).getMensaje());
                        break;

                    case "EXIT":
                        System.out.println("Desconectando...");
                        salida.writeObject(new MensajeProtocolo(Primitiva.EXIT));
                        salida.flush();
                        socket.close();
                        return;

                    case "BADCODE":
                        System.out.println("Cliente: " + Strings.PrimitivaErrorMSG);
                        break;

                    default:
                        // Cualquier comando desconocido se trata como BADCODE
                        salida.writeObject(new MensajeProtocolo(Primitiva.BADCODE, Strings.PrimitivaErrorMSG));
                        System.out.println("Error en Cliente (No command)");
                        salida.flush();
                        break;
                }
            }

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error en ClienteInteractivoTCP: " + e.getMessage());
        } catch (MalMensajeProtocoloException e) {
            System.out.println("Error al crear MensajeProtocolo");
        }
    }
}
