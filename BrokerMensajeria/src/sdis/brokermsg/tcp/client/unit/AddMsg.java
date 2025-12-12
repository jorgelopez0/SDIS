package sdis.brokermsg.tcp.client.unit;

import sdis.brokermsg.tcp.common.MensajeProtocolo;
import sdis.brokermsg.tcp.common.Primitiva;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Cliente unitario que ejecuta la primitiva ADDMSG.
 */
public class AddMsg {
    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Uso: java AddMsg <nombreCola> <mensaje>");
            return;
        }

        final String SERVIDOR = "127.0.0.1";
        final int PUERTO = 2000;

        try (Socket socket = new Socket(SERVIDOR, PUERTO);
             ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {
            salida.writeObject(new MensajeProtocolo(Primitiva.XAUTH, "admin", "$%&/()="));
            entrada.readObject();

            salida.writeObject(new MensajeProtocolo(Primitiva.ADDMSG, args[0], args[1]));
            salida.flush();
            Object respuesta = entrada.readObject();
            System.out.println(((MensajeProtocolo) respuesta).getMensaje());

        } catch (Exception e) {
            System.err.println("Error en AddMsg: " + e.getMessage());
        }
    }
}
