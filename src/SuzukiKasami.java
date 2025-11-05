import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Random;

public class SuzukiKasami {
    public static void main(String[] args) {
        try {
            System.out.println("\n" + "═".repeat(70));
            System.out.println("  ALGORITHME D'EXCLUSION MUTUELLE : SUZUKI-KASAMI (Java RMI)");
            System.out.println("═".repeat(70) + "\n");

            int numNodes = 4;  // Augmenté à 4 nœuds pour plus de complexité
            int basePort = 1099;
            Node[] nodes = new Node[numNodes];
            Random random = new Random();

            System.out.println("📋 Configuration du système :");
            System.out.println("   ├─ Nombre de nœuds : " + numNodes);
            System.out.println("   └─ Port RMI de base : " + basePort + "\n");

            System.out.println("🔧 Initialisation des nœuds...\n");

            // Créer et enregistrer les nœuds
            for (int i = 0; i < numNodes; i++) {
                // Le nœud 0 possède initialement le jeton
                nodes[i] = new Node(i, numNodes, i == 0);

                // Créer un registry pour chaque nœud
                Registry registry = LocateRegistry.createRegistry(basePort + i);
                registry.rebind("Node" + i, nodes[i]);

                System.out.println("✓ Node " + i + " enregistré sur le port " + (basePort + i));
                Thread.sleep(100);
            }

            System.out.println("\n🔗 Connexion des nœuds entre eux...\n");

            // Connecter les nœuds entre eux
            for (int i = 0; i < numNodes; i++) {
                for (int j = 0; j < numNodes; j++) {
                    if (i != j) {
                        Registry registry = LocateRegistry.getRegistry("localhost", basePort + j);
                        NodeInterface remoteNode = (NodeInterface) registry.lookup("Node" + j);
                        nodes[i].registerNode(j, remoteNode);
                    }
                }
                System.out.println("✓ Node " + i + " connecté aux autres nœuds");
            }

            System.out.println("\n" + "═".repeat(70));
            System.out.println("✅ SYSTÈME INITIALISÉ - Simulation en cours...");
            System.out.println("═".repeat(70) + "\n");

            Thread.sleep(1000);

            // Simuler des demandes ALÉATOIRES d'accès à la section critique
            Thread[] requestThreads = new Thread[8];  // 8 requêtes au total

            for (int i = 0; i < requestThreads.length; i++) {
                final int requestId = i;
                requestThreads[i] = new Thread(() -> {
                    try {
                        // Délai aléatoire avant chaque demande (entre 0 et 4 secondes)
                        Thread.sleep(random.nextInt(4000));

                        // Choisir un nœud aléatoire
                        int randomNode = random.nextInt(numNodes);

                        System.out.println("\n⏰ [Requête #" + (requestId + 1) + "] Déclenchement d'une demande...");
                        nodes[randomNode].requestCriticalSection();

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                requestThreads[i].start();
            }

            // Attendre que toutes les requêtes soient traitées
            for (Thread t : requestThreads) {
                t.join();
            }

            System.out.println("\n" + "═".repeat(70));
            System.out.println("🏁 SIMULATION TERMINÉE - Toutes les requêtes ont été traitées");
            System.out.println("═".repeat(70) + "\n");

        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}