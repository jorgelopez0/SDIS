package sdis.brokermsg.rmi.client.unit;

import sdis.brokermsg.rmi.common.BrokerAdmMsg;
import sdis.brokermsg.rmi.common.NotAuthException;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Cliente unitario para hacer peek a una cola específica (solo admin).
 * Uso: java PeekNamed <usuario> <pwd> <cola>
 */
public class PeekNamed {
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Uso: java PeekNamed <usuario> <pwd> <cola>");
            return;
        }

        String usuario = args[0];
        String pwd = args[1];
        String cola=args[2];
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            BrokerAdmMsg stub = (BrokerAdmMsg) registry.lookup("BrokerAdmMsg");
            String token=stub.auth(usuario,pwd);
            String msg = stub.peekQ(token, cola);
            if (msg == null) {
                System.out.println("Cola vacía.");
            } else {
                System.out.println("Primer mensaje: " + msg);
            }

        } catch (NotAuthException e) {
            System.err.println("Token inválido o no es admin.");
        } catch (Exception e) {
            System.err.println("Error en PeekNamed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
