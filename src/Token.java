import java.io.Serializable;
import java.util.LinkedList;
import java.util.Queue;

class Token implements Serializable {
    private static final long serialVersionUID = 1L;

    // LN[j] : dernier numéro de séquence pour lequel le site j a exécuté la SC
    public int[] LN;

    // Queue des requêtes en attente
    public Queue<Integer> queue;

    public Token(int numNodes) {
        this.LN = new int[numNodes] ;
        this.queue = new LinkedList<>();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Token[LN={");
        for (int i = 0; i < LN.length; i++) {
            sb.append(i).append(":").append(LN[i]);
            if (i < LN.length - 1) sb.append(", ");
        }
        sb.append("}, Queue=").append(queue).append("]");
        return sb.toString();
    }
}
