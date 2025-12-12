package sdis.brokermsg.rmi.client.unit;

import sdis.brokermsg.rmi.common.BrokerAdmMsg;
import sdis.brokermsg.rmi.common.NotAuthException;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Cliente unitario para obtener la lista de colas disponibles (solo admin).
 * Uso: java GetQueueList <usuario> <pwd>
 */
public class GetQueueList {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Uso: java GetQueueList <usuario> <pwd>");
            return;
        }

        String usuario = args[0];
        String pwd = args[1];

        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            BrokerAdmMsg stub = (BrokerAdmMsg) registry.lookup("BrokerAdmMsg");
            String token=stub.auth(usuario,pwd);
            String lista = stub.getQueueList(token);
            System.out.println("Colas disponibles: " + lista);

        } catch (NotAuthException e) {
            System.err.println("Token inválido o sin permisos de admin.");
        } catch (Exception e) {
            System.err.println("Error en GetQueueList: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
