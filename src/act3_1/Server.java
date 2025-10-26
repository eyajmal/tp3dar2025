package act3_1;
import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Server{
    private static final int PORT = 1234;
    private static AtomicInteger clientCounter = new AtomicInteger(0);
    
    public static void main(String[] args) {
        try {
            // Création du ServerSocket
            ServerSocket server = new ServerSocket(PORT);
            System.out.println("Serveur multi-thread démarré sur le port " + PORT);
            System.out.println("En attente de connexions clients...");
            
            while (true) {
                // Acceptation des connexions clients
                Socket s = server.accept();
                
                // Création et démarrage du thread client
                ClientProcess client = new ClientProcess(s, clientCounter.incrementAndGet());
                client.start();
            }
        } catch (IOException e) {
            System.err.println("Erreur du serveur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

// Classe ClientProcess qui étend Thread
class ClientProcess extends Thread {
    private Socket socket;
    private int clientNumber;
    
    // Constructeur
    public ClientProcess(Socket s, int clientNumber) {
        this.socket = s;
        this.clientNumber = clientNumber;
    }
    
    // Méthode run
    @Override
    public void run() {
        try {
            // Récupérer les informations du client
            InetAddress clientAddress = socket.getInetAddress();
            String clientIP = clientAddress.getHostAddress();
            
            // Afficher les informations du client côté serveur
            System.out.println("=== Nouveau client connecté ===");
            System.out.println("Client n°" + clientNumber);
            System.out.println("Adresse IP: " + clientIP);
            System.out.println("Port: " + socket.getPort());
            System.out.println("Adresse distante: " + socket.getRemoteSocketAddress());
            System.out.println("================================");
            
            // Créer les flux de communication
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            // Envoyer le numéro d'ordre au client
            out.println("Bienvenue! Vous êtes le client n°" + clientNumber);
            
            // Gérer la communication avec le client
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                System.out.println("Client n°" + clientNumber + " > " + inputLine);
                
                // Répondre au client
                String response = "Serveur: Message '" + inputLine + "' reçu de client n°" + clientNumber;
                out.println(response);
                
                // Si le client envoie "quit", fermer la connexion
                if (inputLine.equalsIgnoreCase("quit")) {
                    out.println("Au revoir client n°" + clientNumber + "!");
                    break;
                }
            }
            
            // Fermer les ressources
            in.close();
            out.close();
            socket.close();
            
            System.out.println("Client n°" + clientNumber + " déconnecté.");
            
        } catch (IOException e) {
            System.err.println("Erreur avec le client n°" + clientNumber + ": " + e.getMessage());
        }
    }
}