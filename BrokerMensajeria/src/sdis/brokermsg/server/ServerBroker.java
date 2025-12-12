package sdis.brokermsg.server;

import sdis.brokermsg.tcp.server.ServidorTCP;
import sdis.brokermsg.rmi.server.LauncherRMI;

/**
 * Punto de entrada del servidor que lanza el servidor RMI (a través de LauncherRMI)
 * y el servidor TCP compartiendo la lógica de negocio y modelo de datos.
 */
public class ServerBroker {

    public static void main(String[] args) {
        try {
            // Inicializar componentes compartidos
            UserManager userManager = new UserManager();
            BrokerMsgDataModel dataModel = new BrokerMsgDataModel();
            BrokerMsgBusinessLogic logic = new BrokerMsgBusinessLogic(userManager, dataModel);

            // Lanzar servidor RMI
            LauncherRMI.iniciarRMI(logic);

            // Lanzar servidor TCP en un hilo independiente
            Thread tcpServer = new Thread(() -> {
                ServidorTCP servidor = new ServidorTCP(logic);
                servidor.iniciar();
            });
            tcpServer.start();

        } catch (Exception e) {
            System.err.println("Error en el launcher del servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
