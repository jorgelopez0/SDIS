package sdis.brokermsg.rmi.server;

import sdis.brokermsg.rmi.common.Authenticator;
import sdis.brokermsg.rmi.common.BadAuthException;
import sdis.brokermsg.rmi.common.NotAuthException;
import sdis.brokermsg.server.BrokerMsgBusinessLogic;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implementación remota de la interfaz Authenticator.
 * Gestiona la creación y validación de tokens de sesión para usuarios autenticados.
 */
public class AuthenticatorImpl extends UnicastRemoteObject implements Authenticator {

    private final BrokerMsgBusinessLogic businessLogic;

    /**
     * Constructor que recibe la lógica de negocio compartida.
     *
     * @param logic Objeto que contiene la lógica y validación de usuarios y tokens.
     * @throws RemoteException Si hay un error al exportar el objeto remoto.
     */
    public AuthenticatorImpl(BrokerMsgBusinessLogic logic) throws RemoteException {
        super();
        this.businessLogic = logic;
    }

    @Override
    public String connect(String usuario, String password) throws RemoteException, BadAuthException {
        String respuesta = businessLogic.conectar(usuario,password);
        if(respuesta==null){
            throw new BadAuthException();
        }
        return respuesta;
    }

    @Override
    public void checkToken(String token) throws RemoteException, NotAuthException {
        if (!businessLogic.esTokenValido(token)) {
            throw new NotAuthException("Token inválido o no autenticado.");
        }
    }
}
