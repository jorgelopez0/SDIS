package sdis.brokermsg.rmi.client.unit;

import sdis.brokermsg.rmi.common.BrokerMsg;
import sdis.brokermsg.rmi.common.NotAuthException;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Cliente unitario para añadir un mensaje a una cola específica.
 * Uso: java AddNamed <usuario> <pwd> <cola> <mensaje>
 */
public class AddNamed {
    public static void main(String[] args) {
        if (args.length < 4) {
            System.out.println("Uso: java AddNamed <usuario> <pwd> <cola> <mensaje>");
            return;
        }

        String usuario = args[0];
        String pwd=args[1];
        String cola = args[2];
        String mensaje = args[3];

        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            BrokerMsg stub = (BrokerMsg) registry.lookup("BrokerMsg");
            String token=stub.auth(usuario,pwd);

            stub.add2Q(token, cola, mensaje);
            System.out.println("Mensaje añadido a la cola " + cola);

        } catch (NotAuthException e) {
            System.err.println("Permisos insuficientes o token inválido.");
        } catch (Exception e) {
            System.err.println("Error en AddNamed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
