package sdis.brokermsg.rmi.server;

import sdis.brokermsg.rmi.common.Authenticator;
import sdis.brokermsg.rmi.common.BadAuthException;
import sdis.brokermsg.rmi.common.BrokerAdmMsg;
import sdis.brokermsg.rmi.common.NotAuthException;
import sdis.brokermsg.server.BrokerMsgBusinessLogic;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implementación remota de la interfaz de administrador {@link BrokerAdmMsg}.
 * Expone operaciones exclusivas para usuarios con privilegios de administración,
 * además de las operaciones estándar heredadas de {@link sdis.brokermsg.rmi.common.BrokerMsg}.
 */
public class BrokerAdmMsgImpl extends UnicastRemoteObject implements BrokerAdmMsg {

    private final BrokerMsgBusinessLogic businessLogic;
    private final Authenticator authenticator;

    /**
     * Constructor que inicializa la lógica de negocio.
     *
     * @param businessLogic Lógica de negocio compartida entre TCP y RMI.
     * @param authenticator Autenticador para comprobar sesiones.
     * @throws RemoteException Si ocurre un error de conexión RMI.
     */
    public BrokerAdmMsgImpl(BrokerMsgBusinessLogic businessLogic, Authenticator authenticator) throws RemoteException {
        this.businessLogic = businessLogic;
        this.authenticator = authenticator;
    }

    // ======== MÉTODOS DE USUARIO ========

    @Override
    public String auth(String usuario, String password) throws RemoteException, BadAuthException {
        return authenticator.connect(usuario, password);
    }

    @Override
    public void add2Q(String token, String mensaje) throws RemoteException, NotAuthException {
        authenticator.checkToken(token);
        businessLogic.add2Q(token, mensaje);
    }

    @Override
    public void add2Q(String token, String cola, String mensaje) throws RemoteException, NotAuthException {
        authenticator.checkToken(token);
        try {
            businessLogic.add2Q(token, cola, mensaje);
        }catch (IllegalArgumentException e){
            throw new NotAuthException(e.getMessage());
        }
    }

    @Override
    public String readQ(String token) throws RemoteException, NotAuthException {
        authenticator.checkToken(token);
        return businessLogic.readQ(token);
    }

    @Override
    public String readQ(String token, String cola) throws RemoteException, NotAuthException {
        authenticator.checkToken(token);
        return businessLogic.readQ(token, cola);
    }

    // ======== MÉTODOS EXCLUSIVOS DE ADMINISTRADOR ========

    @Override
    public String peekQ(String token) throws RemoteException, NotAuthException {
        authenticator.checkToken(token);
        return businessLogic.peekQ(token);
    }

    @Override
    public String peekQ(String token, String cola) throws RemoteException, NotAuthException {
        authenticator.checkToken(token);
        try {
            return businessLogic.peekQ(token, cola);
        }catch (IllegalArgumentException e){
            throw new NotAuthException(e.getMessage());
        }
    }

    @Override
    public String deleteQ(String token, String cola) throws RemoteException, NotAuthException {
        authenticator.checkToken(token);
        try {
            return businessLogic.deleteQ(token, cola);
        }catch(IllegalArgumentException e){
            throw new NotAuthException(e.getMessage());
        }
    }

    @Override
    public String getQueueList(String token) throws RemoteException, NotAuthException {
        authenticator.checkToken(token);
        try{
            return businessLogic.getQueueList(token);
        }catch (IllegalArgumentException e){
            throw new NotAuthException(e.getMessage());
        }
    }
}
