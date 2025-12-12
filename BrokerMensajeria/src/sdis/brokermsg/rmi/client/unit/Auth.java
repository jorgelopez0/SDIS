package sdis.brokermsg.rmi.client.unit;

import sdis.brokermsg.rmi.common.Authenticator;
import sdis.brokermsg.rmi.common.BadAuthException;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Cliente unitario para probar la autenticación RMI.
 * Uso: java usuario contraseña
 */
public class Auth {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Uso: java Auth <usuario> <contraseña>");
            return;
        }

        String usuario = args[0];
        String password = args[1];

        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            Authenticator auth = (Authenticator) registry.lookup("Authenticator");

            String token = auth.connect(usuario, password);

            if (token == null) {
                System.out.println("Autenticación fallida.");
            } else {
                System.out.println("Token obtenido: " + token);
            }

        } catch (BadAuthException e) {
            System.err.println("Credenciales incorrectas.");
        } catch (Exception e) {
            System.err.println("Error en Auth: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
