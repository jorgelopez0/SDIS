package sdis.brokermsg.rmi.server;

import sdis.brokermsg.rmi.common.BadAuthException;
import sdis.brokermsg.rmi.common.BrokerMsg;
import sdis.brokermsg.rmi.common.NotAuthException;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implementación remota de la interfaz {@link BrokerMsg} para usuarios normales.
 * Esta clase actúa como subrogado y delega sus operaciones en un objeto administrador
 * que implementa {@link sdis.brokermsg.rmi.common.BrokerAdmMsg}.
 */
public class BrokerMsgImpl extends UnicastRemoteObject implements BrokerMsg {

    private final BrokerAdmMsgImpl brokerAdmMsg;

    /**
     * Constructor que recibe el delegado que contiene la lógica real.
     *
     * @param brokerAdmMsg Objeto que implementa la lógica del administrador,
     *                 utilizado como delegado.
     * @throws RemoteException Si ocurre un error de conexión RMI.
     */
    public BrokerMsgImpl(BrokerAdmMsgImpl brokerAdmMsg) throws RemoteException {
        this.brokerAdmMsg = brokerAdmMsg;
    }

    // ======== MÉTODOS DE USUARIO ========

    @Override
    public String auth(String usuario, String password) throws RemoteException, BadAuthException {
        return brokerAdmMsg.auth(usuario,password);
    }

    @Override
    public void add2Q(String token, String mensaje) throws RemoteException, NotAuthException {
        brokerAdmMsg.add2Q(token, mensaje);
    }

    @Override
    public void add2Q(String token, String cola, String mensaje) throws RemoteException {
        brokerAdmMsg.add2Q(token, cola, mensaje);
    }

    @Override
    public String readQ(String token) throws RemoteException {
        return brokerAdmMsg.readQ(token);
    }

    @Override
    public String readQ(String token, String cola) throws RemoteException {
        return brokerAdmMsg.readQ(token, cola);
    }
}
