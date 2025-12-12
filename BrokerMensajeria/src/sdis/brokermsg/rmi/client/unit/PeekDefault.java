package sdis.brokermsg.rmi.client.unit;

import sdis.brokermsg.rmi.common.BrokerAdmMsg;
import sdis.brokermsg.rmi.common.NotAuthException;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Cliente unitario para hacer peek a la cola DEFAULT (solo admin).
 * Uso: java PeekDefault <usuario> <pwd>
 */
public class PeekDefault {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Uso: java PeekDefault <usuario> <pwd>");
            return;
        }

        String usuario = args[0];
        String pwd=args[1];

        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            BrokerAdmMsg stub = (BrokerAdmMsg) registry.lookup("BrokerAdmMsg");
            String token=stub.auth(usuario, pwd);

            String msg = stub.peekQ(token);
            if (msg == null) {
                System.out.println("Cola vacía.");
            } else {
                System.out.println("Primer mensaje: " + msg);
            }

        } catch (NotAuthException e) {
            System.err.println("Token inválido o no es admin.");
        } catch (Exception e) {
            System.err.println("Error en PeekDefault: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
