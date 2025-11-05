import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

class Node extends UnicastRemoteObject implements NodeInterface {
    private static final long serialVersionUID = 1L;

    private int nodeId;
    private int numNodes;

    // RN[j] : plus grand numéro de séquence de requête reçue du site j
    private int[] RN;

    // Numéro de séquence local
    private int sequenceNumber;

    // Le jeton (null si le nœud ne l'a pas)
    private Token token;

    // Indique si le nœud demande la section critique
    private boolean requesting;

    // Map des références distantes des autres nœuds
    private Map<Integer, NodeInterface> nodes;

    // Pour simuler des délais réalistes
    private Random random;

    public Node(int nodeId, int numNodes, boolean hasToken) throws RemoteException {
        super();
        this.nodeId = nodeId;
        this.numNodes = numNodes;
        this.RN = new int[numNodes];
        this.sequenceNumber = 0;
        this.requesting = false;
        this.nodes = new HashMap<>();
        this.random = new Random();

        // Le premier nœud possède initialement le jeton
        if (hasToken) {
            this.token = new Token(numNodes);
            System.out.println("🔑 Node " + nodeId + " possède initialement le JETON");
        }
    }

    @Override
    public int getNodeId() throws RemoteException {
        return nodeId;
    }

    // Enregistrer les références des autres nœuds
    public void registerNode(int id, NodeInterface node) {
        nodes.put(id, node);
    }

    // Demander l'accès à la section critique
    public synchronized void requestCriticalSection() {
        requesting = true;
        sequenceNumber++;
        RN[nodeId] = sequenceNumber;

        System.out.println("\n" + "=".repeat(70));
        System.out.println("📢 Node " + nodeId + " demande l'accès à la SECTION CRITIQUE");
        System.out.println("   ├─ Numéro de séquence : " + sequenceNumber);
        System.out.println("   └─ Possède le jeton : " + (token != null ? "OUI ✓" : "NON ✗"));
        System.out.println("=".repeat(70));

        // Si le nœud n'a pas le jeton, envoyer des requêtes à tous
        if (token == null) {
            System.out.println("📡 Node " + nodeId + " envoie un BROADCAST REQ(" + sequenceNumber + ") à tous les nœuds");

            int broadcastCount = 0;
            for (Map.Entry<Integer, NodeInterface> entry : nodes.entrySet()) {
                try {
                    // Simuler un délai réseau aléatoire
                    Thread.sleep(random.nextInt(100) + 50);
                    entry.getValue().requestToken(nodeId, sequenceNumber);
                    broadcastCount++;
                    System.out.println("   ├─ REQ(" + sequenceNumber + ") envoyé à Node " + entry.getKey());
                } catch (RemoteException e) {
                    System.err.println("   └─ ❌ Erreur lors de l'envoi à Node " + entry.getKey());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            System.out.println("   └─ ✓ Broadcast terminé : " + broadcastCount + " messages envoyés");

            System.out.println("⏳ Node " + nodeId + " attend la réception du JETON...");

            // Attendre de recevoir le jeton
            while (token == null) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        } else {
            System.out.println("✓ Node " + nodeId + " possède déjà le jeton, accès immédiat !");
        }

        // Entrer dans la section critique
        enterCriticalSection();
    }

    @Override
    public synchronized void requestToken(int requestingNodeId, int seqNum) throws RemoteException {
        RN[requestingNodeId] = Math.max(RN[requestingNodeId], seqNum);

        System.out.println("📨 Node " + nodeId + " reçoit REQ(" + seqNum + ") de Node " + requestingNodeId);
        System.out.println("   ├─ RN[" + requestingNodeId + "] mis à jour : " + RN[requestingNodeId]);
        System.out.println("   ├─ Possède le jeton : " + (token != null ? "OUI" : "NON"));
        System.out.println("   └─ En cours d'utilisation : " + (requesting ? "OUI" : "NON"));

        // Si le nœud a le jeton et ne l'utilise pas
        if (token != null && !requesting) {
            // Vérifier si la requête est nouvelle (RN[j] = LN[j] + 1)
            if (RN[requestingNodeId] == token.LN[requestingNodeId] + 1) {
                System.out.println("   └─ ✓ Condition satisfaite (RN[" + requestingNodeId + "]=" + RN[requestingNodeId] +
                        " == LN[" + requestingNodeId + "]+1=" + (token.LN[requestingNodeId] + 1) + ")");
                sendToken(requestingNodeId);
            } else {
                System.out.println("   └─ ✗ Condition NON satisfaite (RN=" + RN[requestingNodeId] +
                        " vs LN+1=" + (token.LN[requestingNodeId] + 1) + ")");
            }
        } else if (token != null && requesting) {
            System.out.println("   └─ ⏸ Node " + nodeId + " utilise actuellement le jeton");
        }
    }

    @Override
    public synchronized void receiveToken(Token receivedToken) throws RemoteException {
        System.out.println("\n🔑 Node " + nodeId + " REÇOIT le JETON");
        System.out.println("   └─ État du jeton : " + receivedToken);
        this.token = receivedToken;
        notifyAll();
    }

    private void enterCriticalSection() {
        System.out.println("\n" + "█".repeat(70));
        System.out.println("🔒 Node " + nodeId + " ENTRE dans la SECTION CRITIQUE");
        System.out.println("   └─ Début de consommation des ressources...");
        System.out.println("█".repeat(70));

        // Simuler l'exécution de la section critique avec un temps aléatoire
        try {
            int executionTime = random.nextInt(2000) + 1500;
            for (int i = 0; i < 5; i++) {
                Thread.sleep(executionTime / 5);
                System.out.println("⚙️  Node " + nodeId + " travaille en SC... [" + ((i+1)*20) + "%]");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\n" + "█".repeat(70));
        System.out.println("🔓 Node " + nodeId + " SORT de la SECTION CRITIQUE");
        System.out.println("   └─ Ressources libérées");
        System.out.println("█".repeat(70));

        // Mettre à jour LN[nodeId] avec le numéro de séquence actuel
        token.LN[nodeId] = sequenceNumber;
        requesting = false;

        System.out.println("📝 Node " + nodeId + " met à jour le jeton : LN[" + nodeId + "] = " + sequenceNumber);

        // Vérifier les requêtes en attente
        checkAndSendToken();
    }

    private synchronized void checkAndSendToken() {
        System.out.println("\n🔍 Node " + nodeId + " vérifie les requêtes en attente...");

        // Ajouter les nœuds avec des requêtes en attente à la queue
        int addedToQueue = 0;
        for (int j = 0; j < numNodes; j++) {
            if (j != nodeId && RN[j] == token.LN[j] + 1 && !token.queue.contains(j)) {
                token.queue.add(j);
                addedToQueue++;
                System.out.println("   ├─ Node " + j + " ajouté à la file (RN[" + j + "]=" + RN[j] +
                        " > LN[" + j + "]=" + token.LN[j] + ")");
            }
        }

        if (addedToQueue == 0) {
            System.out.println("   └─ Aucune requête en attente");
        }

        // Si la queue n'est pas vide, envoyer le jeton au premier nœud
        if (!token.queue.isEmpty()) {
            int nextNode = token.queue.poll();
            System.out.println("📤 File non vide, envoi du jeton au prochain nœud...");
            sendToken(nextNode);
        } else {
            System.out.println("🔑 Node " + nodeId + " conserve le JETON (aucune demande en attente)");
        }
    }

    private void sendToken(int destinationNodeId) {
        try {
            System.out.println("\n🚀 Node " + nodeId + " ENVOIE le jeton à Node " + destinationNodeId);
            System.out.println("   └─ État du jeton : " + token);

            // Simuler un délai réseau
            Thread.sleep(random.nextInt(150) + 100);

            nodes.get(destinationNodeId).receiveToken(token);
            token = null;

            System.out.println("   └─ ✓ Transfert réussi, Node " + nodeId + " n'a plus le jeton");
        } catch (RemoteException e) {
            System.err.println("   └─ ❌ Erreur lors de l'envoi du jeton au nœud " + destinationNodeId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
