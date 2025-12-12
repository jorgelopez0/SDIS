package sdis.brokermsg.rmi.client.unit;

import sdis.brokermsg.rmi.common.BrokerMsg;
import sdis.brokermsg.rmi.common.NotAuthException;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Cliente unitario para añadir un mensaje a la cola DEFAULT.
 * Uso: java AddDefault <usuario> <pwd> <mensaje>
 */
public class AddDefault {
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Uso: java AddDefault <usuario> <pwd> <mensaje>");
            return;
        }

        String usuario = args[0];
        String password = args[1];
        String mensaje = args[2];


        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            BrokerMsg stub = (BrokerMsg) registry.lookup("BrokerMsg");
            String token=stub.auth(usuario,password);

            stub.add2Q(token, mensaje);
            System.out.println("Mensaje añadido a la cola DEFAULT.");

        } catch (NotAuthException e) {
            System.err.println("Token inválido o sin permisos.");
        } catch (Exception e) {
            System.err.println("Error en AddDefault: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
