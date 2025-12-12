package sdis.brokermsg.tcp.client.unit;

import sdis.brokermsg.tcp.common.MensajeProtocolo;
import sdis.brokermsg.tcp.common.Primitiva;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Cliente unitario que ejecuta la primitiva DELETEQ para eliminar una cola (requiere ser admin).
 */
public class DeleteQ {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Uso: java DeleteQ <nombreCola>");
            return;
        }

        final String SERVIDOR = "127.0.0.1";
        final int PUERTO = 2000;

        try (Socket socket = new Socket(SERVIDOR, PUERTO);
             ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {

            salida.writeObject(new MensajeProtocolo(Primitiva.XAUTH, "admin", "$%&/()="));
            entrada.readObject();

            salida.writeObject(new MensajeProtocolo(Primitiva.DELETEQ, args[0], null));
            Object respuesta = entrada.readObject();
            System.out.println(((MensajeProtocolo) respuesta).getMensaje());

        } catch (Exception e) {
            System.err.println("Error en DeleteQ: " + e.getMessage());
        }
    }
}