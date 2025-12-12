package sdis.brokermsg.tcp.client.unit;

import sdis.brokermsg.tcp.common.MalMensajeProtocoloException;
import sdis.brokermsg.tcp.common.MensajeProtocolo;
import sdis.brokermsg.tcp.common.Primitiva;

import java.io.*;
import java.net.Socket;

/**
 * Cliente que se autentica con XAUTH y luego envía un mensaje a una cola usando ADDMSG.
 */
public class AuthAddMsg {
    public static void main(String[] args) {
        if (args.length != 4) {
            System.out.println("Uso: java AuthAddMsg <usuario> <contraseña> <nombre_cola> <mensaje>");
            return;
        }

        final String SERVIDOR = "127.0.0.1";
        final int PUERTO = 2000;

        try (Socket socket = new Socket(SERVIDOR, PUERTO);
             ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {

            // Autenticación
            salida.writeObject(new MensajeProtocolo(Primitiva.XAUTH, args[0], args[1]));
            salida.flush();
            System.out.println(((MensajeProtocolo) entrada.readObject()).getMensaje());

            // Enviar mensaje a la cola
            salida.writeObject(new MensajeProtocolo(Primitiva.ADDMSG, args[2], args[3]));
            salida.flush();
            System.out.println(((MensajeProtocolo) entrada.readObject()).getMensaje());

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error en AuthAddMsg: " + e.getMessage());
        } catch (MalMensajeProtocoloException e) {
            System.out.println("Error al crear MensajeProtocolo");
        }
    }
}
