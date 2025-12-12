package sdis.brokermsg.rmi.server;

import sdis.brokermsg.rmi.common.Authenticator;
import sdis.brokermsg.rmi.common.BrokerAdmMsg;
import sdis.brokermsg.rmi.common.BrokerMsg;
import sdis.brokermsg.server.BrokerMsgBusinessLogic;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Clase encargada de registrar los objetos remotos RMI.
 * Se invoca desde ServerBroker.
 */
public class LauncherRMI {

    /**
     * Registra los objetos RMI en el registro con nombres definidos.
     *
     * @param logic Instancia compartida de la lógica de negocio.
     * @throws Exception Si ocurre un error en el registro.
     */
    public static void iniciarRMI(BrokerMsgBusinessLogic logic) throws Exception {
        try {
            LocateRegistry.createRegistry(1099);
            System.out.println("Registro RMI creado en el puerto 1099");
        } catch (Exception e) {
            System.out.println("Registro RMI ya estaba iniciado.");
        }

        Registry registry = LocateRegistry.getRegistry();

        Authenticator auth = new AuthenticatorImpl(logic);
        BrokerAdmMsgImpl admin = new BrokerAdmMsgImpl(logic,auth);
        BrokerMsgImpl user = new BrokerMsgImpl(admin); // delegación

        registry.rebind("Authenticator", auth);
        registry.rebind("BrokerMsg", user);
        registry.rebind("BrokerAdmMsg", admin);

        System.out.println("Servicios RMI publicados correctamente.");
    }
}
