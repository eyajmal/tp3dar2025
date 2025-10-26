package act3_1;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {

    private static final String SERVER_IP = "10.110.130.25"; 
    private static final int SERVER_PORT = 1234;

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);

        try {
            
            InetAddress serverAddress = InetAddress.getByName(SERVER_IP);

            InetSocketAddress serverSocketAddress = new InetSocketAddress(serverAddress, SERVER_PORT);

            Socket socket = new Socket();
            socket.connect(serverSocketAddress);

            System.out.println("Connecté au serveur " + serverSocketAddress);

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String serverResponse = in.readLine();
            System.out.println(serverResponse);

            System.out.println("Tapez vos messages (tapez 'quit' pour quitter):");

            // Thread pour lire les messages venant du serveur
            Thread readerThread = new Thread(() -> {
                try {
                    String response;
                    while ((response = in.readLine()) != null) {
                        System.out.println(response);
                    }
                } catch (IOException e) {
                    System.out.println("Connexion au serveur perdue.");
                }
            });
            readerThread.start();

            //Boucle d’envoi des messages
            String userInput;
            while (true) {
                userInput = scanner.nextLine();
                out.println(userInput);

                if (userInput.equalsIgnoreCase("quit")) {
                    break;
                }
            }

            scanner.close();
            socket.close();
            System.out.println("Déconnexion...");

        } catch (UnknownHostException e) {
            System.err.println("Hôte inconnu: " + SERVER_IP);
            
}}}