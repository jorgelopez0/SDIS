package sdis.brokermsg.rmi.client.unit;

import sdis.brokermsg.rmi.common.BrokerAdmMsg;
import sdis.brokermsg.rmi.common.NotAuthException;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Cliente unitario para eliminar una cola específica (solo admin).
 * Uso: java DeleteQueue <usuario> <pwd> <cola>
 */
public class DeleteQueue {
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Uso: java DeleteQueue <usuario> <pwd> <cola>");
            return;
        }

        String usuario = args[0];
        String pwd = args[1];
        String cola = args[2];

        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            BrokerAdmMsg stub = (BrokerAdmMsg) registry.lookup("BrokerAdmMsg");
            String token=stub.auth(usuario,pwd);
            String res = stub.deleteQ(token, cola);
            System.out.println("Resultado: " + res);

        } catch (NotAuthException e) {
            System.err.println("Token inválido o sin permisos de admin.");
        } catch (Exception e) {
            System.err.println("Error en DeleteQueue: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
