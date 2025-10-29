package act3_2;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CalculatorClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 1234;
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {
            
            // Lire le message de bienvenue
            String welcome = (String) in.readObject();
            System.out.println(welcome);
            System.out.println("Calculatrice connectée au serveur " + SERVER_HOST + ":" + SERVER_PORT);
            System.out.println("Format: nombre opérateur nombre (ex: 5 + 3)");
            System.out.println("Opérateurs: +, -, *, /");
            System.out.println("Tapez 'q' comme opérateur pour quitter");
            System.out.println("----------------------------------------");
            
            while (true) {
                // Saisie de l'opération
                System.out.print("Opération > ");
                String input = scanner.nextLine().trim();
                
                if (input.equalsIgnoreCase("q")) {
                    // Envoyer une opération de déconnexion
                    Operation quitOp = new Operation(0, 0, 'q');
                    out.writeObject(quitOp);
                    out.flush();
                    break;
                }
                
                try {
                    // Parser l'opération
                    String[] parts = input.split(" ");
                    if (parts.length != 3) {
                        System.out.println("Format invalide! Utilisez: nombre opérateur nombre");
                        continue;
                    }
                    
                    double op1 = Double.parseDouble(parts[0]);
                    char operator = parts[1].charAt(0);
                    double op2 = Double.parseDouble(parts[2]);
                    
                    // Vérifier l'opérateur
                    if ("+-*/".indexOf(operator) == -1) {
                        System.out.println("Opérateur non supporté! Utilisez: +, -, *, /");
                        continue;
                    }
                    
                    // Créer et envoyer l'opération
                    Operation operation = new Operation(op1, op2, operator);
                    out.writeObject(operation);
                    out.flush();
                    
                    // Recevoir le résultat
                    Operation resultOp = (Operation) in.readObject();
                    System.out.println("Résultat: " + resultOp);
                    System.out.println("----------------------------------------");
                    
                } catch (NumberFormatException e) {
                    System.out.println("Nombre invalide!");
                } catch (Exception e) {
                    System.out.println("Erreur: " + e.getMessage());
                }
            }
            
            scanner.close();
            System.out.println("Déconnexion...");
            
        } catch (UnknownHostException e) {
            System.err.println("Hôte inconnu: " + SERVER_HOST);
        } catch (IOException e) {
            System.err.println("Erreur de connexion: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Erreur de format de données: " + e.getMessage());
        }
    }
}