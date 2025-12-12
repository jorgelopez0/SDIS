package sdis.brokermsg.tcp.client.unit;

// Lee un único mensaje de una cola con READQ, pasando la cola como argumento

import sdis.brokermsg.tcp.common.MensajeProtocolo;
import sdis.brokermsg.tcp.common.Primitiva;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Cliente unitario que ejecuta la primitiva DELETEQ para eliminar una cola (requiere ser admin).
 */

public class ReadQ {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Uso: java ReadQ <nombreCola>");
            return;
        }

        final String SERVIDOR = "127.0.0.1";
        final int PUERTO = 2000;

        try (Socket socket = new Socket(SERVIDOR, PUERTO);
             ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {

            salida.writeObject(new MensajeProtocolo(Primitiva.XAUTH, "usuario1", "pwd1"));
            entrada.readObject();

            salida.writeObject(new MensajeProtocolo(Primitiva.READQ, args[0], null));
            Object respuesta = entrada.readObject();
            System.out.println("Leído: " + ((MensajeProtocolo) respuesta).getMensaje());

        } catch (Exception e) {
            System.err.println("Error en ReadQ: " + e.getMessage());
        }
    }
}
