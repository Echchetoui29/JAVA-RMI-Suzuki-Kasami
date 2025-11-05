import java.rmi.Remote;
import java.rmi.RemoteException;

interface NodeInterface extends Remote {
    void requestToken(int requestingNodeId, int sequenceNumber) throws RemoteException;
    void receiveToken(Token token) throws RemoteException;
    int getNodeId() throws RemoteException;
}
