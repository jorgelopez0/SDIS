package sdis.brokermsg.tcp.client.unit;

import sdis.brokermsg.tcp.common.MalMensajeProtocoloException;
import sdis.brokermsg.tcp.common.MensajeProtocolo;
import sdis.brokermsg.tcp.common.Primitiva;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Cliente unitario que ejecuta la primitiva XAUTH (autenticación).
 */
public class Auth {

    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Uso: java Auth <usuario> <contraseña>");
            return;
        }

        final String SERVIDOR = "127.0.0.1";
        final int PUERTO = 2000;

        try (Socket socket = new Socket(SERVIDOR, PUERTO);
             ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {

            MensajeProtocolo bienvenida = (MensajeProtocolo) entrada.readObject();
            if (bienvenida.getPrimitiva() == Primitiva.ERROR) {
                salida.writeObject(new MensajeProtocolo(Primitiva.ERROR_OK));
                return;
            }

            MensajeProtocolo mensajeAuth = new MensajeProtocolo(Primitiva.XAUTH, args[0], args[1]);
            salida.writeObject(mensajeAuth);
            salida.flush();

            MensajeProtocolo respuestaAuth = (MensajeProtocolo) entrada.readObject();
            System.out.println("Auth -> " + respuestaAuth.getMensaje());

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error en Auth: " + e.getMessage());
        } catch (MalMensajeProtocoloException e) {
            System.out.println("Error al crear MensajeProtocolo");
        }
    }
}
