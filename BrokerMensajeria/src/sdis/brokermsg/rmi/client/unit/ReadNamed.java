package sdis.brokermsg.rmi.client.unit;

import sdis.brokermsg.rmi.common.BrokerMsg;
import sdis.brokermsg.rmi.common.NotAuthException;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Cliente unitario para leer un mensaje de una cola específica.
 * Uso: java ReadNamed <usuario> <pwd> <cola>
 */
public class ReadNamed {
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Uso: java ReadNamed <usuario> <pwd> <cola>");
            return;
        }

        String usuario = args[0];
        String pwd=args[1];
        String cola = args[2];

        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            BrokerMsg stub = (BrokerMsg) registry.lookup("BrokerMsg");
            String token=stub.auth(usuario,pwd);
            String msg = stub.readQ(token, cola);
            if (msg == null) {
                System.out.println("Cola vacía.");
            } else {
                System.out.println("Mensaje leído: " + msg);
            }

        } catch (NotAuthException e) {
            System.err.println("Token inválido o sin permisos.");
        } catch (Exception e) {
            System.err.println("Error en ReadNamed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
