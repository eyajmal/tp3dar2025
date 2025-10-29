package act3_2;

import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerCalculatorMultiThread {
    private static final int PORT = 1234;
    private static AtomicInteger clientCounter = new AtomicInteger(0);
    private static AtomicInteger globalOperationCounter = new AtomicInteger(0);
    
    public static void main(String[] args) {
        try {
            ServerSocket server = new ServerSocket(PORT);
            System.out.println("=== Serveur Calculatrice Multi-threads ===");
            System.out.println("Serveur démarré sur le port " + PORT);
            System.out.println("En attente de connexions clients...");
            System.out.println("===========================================");
            
            while (true) {
                Socket clientSocket = server.accept();
                CalculatorClientProcess client = new CalculatorClientProcess(clientSocket, 
                    clientCounter.incrementAndGet(), globalOperationCounter);
                client.start();
            }
        } catch (IOException e) {
            System.err.println("Erreur du serveur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}