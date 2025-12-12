package sdis.brokermsg.rmi.client;

import sdis.brokermsg.rmi.common.*;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

/**
 * Cliente interactivo que permite autenticarse y ejecutar operaciones
 * contra el servidor RMI de mensajería.
 */
public class ClienteInteractivoRMI {

    private static String token = null;
    private static BrokerMsg broker;
    private static BrokerAdmMsg brokerAdmin;

    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("192.168.167.41", 1099);

            broker = (BrokerMsg) registry.lookup("BrokerMsg");
            brokerAdmin = (BrokerAdmMsg) registry.lookup("BrokerAdmMsg");

            Scanner scanner = new Scanner(System.in);

            System.out.println("===== CLIENTE INTERACTIVO RMI =====");
            System.out.print("Usuario: ");
            String user = scanner.nextLine();
            System.out.print("Contraseña: ");
            String pass = scanner.nextLine();

            try {
                token = broker.auth(user, pass);
                if (token == null) {
                    System.err.println("Autenticación fallida: credenciales incorrectas.");
                    return;
                }
                System.out.println("Autenticación correcta. Token recibido: " + token);
            } catch (BadAuthException e) {
                System.err.println("Error de autenticación: " + e.getMessage());
                return;
            }

            while (true) {
                System.out.println("\nSeleccione una operación:");
                System.out.println("1 - Añadir mensaje (cola DEFAULT)");
                System.out.println("2 - Añadir mensaje a cola específica");
                System.out.println("3 - Leer mensaje (cola DEFAULT)");
                System.out.println("4 - Leer mensaje de cola específica");
                System.out.println("5 - Peek (solo admin)");
                System.out.println("6 - Eliminar cola (solo admin)");
                System.out.println("7 - Ver colas disponibles (solo admin)");
                System.out.println("0 - Salir");
                System.out.print("> ");

                String opcion = scanner.nextLine();

                try {
                    switch (opcion) {
                        case "1":
                            System.out.print("Mensaje: ");
                            String msg1 = scanner.nextLine();
                            broker.add2Q(token, msg1);
                            System.out.println("Mensaje añadido a DEFAULT.");
                            break;

                        case "2":
                            System.out.print("Cola: ");
                            String cola2 = scanner.nextLine();
                            System.out.print("Mensaje: ");
                            String msg2 = scanner.nextLine();
                            broker.add2Q(token, cola2, msg2);
                            System.out.println("Mensaje añadido a " + cola2 + ".");
                            break;

                        case "3":
                            String msg3 = broker.readQ(token);
                            if (msg3 == null) {
                                System.out.println("[VACÍO]");
                            } else {
                                System.out.println("Mensaje leído: " + msg3);
                            }
                            break;

                        case "4":
                            System.out.print("Cola: ");
                            String cola4 = scanner.nextLine();
                            String msg4 = broker.readQ(token, cola4);
                            if (msg4 == null) {
                                System.out.println("[VACÍO]");
                            } else {
                                System.out.println("Mensaje leído: " + msg4);
                            }
                            break;

                        case "5":
                            System.out.print("Cola (ENTER para DEFAULT): ");
                            String cola5 = scanner.nextLine();
                            String peek;
                            if (cola5.isEmpty()) {
                                peek = brokerAdmin.peekQ(token);
                            } else {
                                peek = brokerAdmin.peekQ(token, cola5);
                            }
                            if (peek == null) {
                                System.out.println("[VACÍO]");
                            } else {
                                System.out.println("Primer mensaje: " + peek);
                            }
                            break;

                        case "6":
                            System.out.print("Cola a eliminar: ");
                            String cola6 = scanner.nextLine();
                            String res6 = brokerAdmin.deleteQ(token, cola6);
                            System.out.println("Resultado: " + res6);
                            break;

                        case "7":
                            String lista = brokerAdmin.getQueueList(token);
                            System.out.println("Colas disponibles: " + lista);
                            break;

                        case "0":
                            System.out.println("Cerrando cliente.");
                            return;

                        default:
                            System.out.println("Opción no válida.");
                    }
                } catch (NotAuthException e) {
                    System.err.println("Token inválido o sin permisos: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Error inesperado: " + e.getMessage());
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            System.err.println("Error al iniciar el cliente RMI: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
