package sdis.brokermsg.tcp.client.unit;

import sdis.brokermsg.tcp.common.MensajeProtocolo;
import sdis.brokermsg.tcp.common.Primitiva;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Cliente unitario que ejecuta la primitiva STATE para consultar el estado del servidor.
 */
public class State {
    public static void main(String[] args) {
        if(args.length!=0){
            System.out.println("Uso: java State");
            return;
        }
        final String SERVIDOR = "127.0.0.1";
        final int PUERTO = 2000;

        try (Socket socket = new Socket(SERVIDOR, PUERTO);
             ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {

            salida.writeObject(new MensajeProtocolo(Primitiva.XAUTH, "admin", "$%&/()="));
            entrada.readObject();

            salida.writeObject(new MensajeProtocolo(Primitiva.STATE));
            Object respuesta = entrada.readObject();
            System.out.println("Estado: " + ((MensajeProtocolo) respuesta).getMensaje());

        } catch (Exception e) {
            System.err.println("Error en State: " + e.getMessage());
        }
    }
}