package act3_2;

import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicInteger;

class CalculatorClientProcess extends Thread {
    private Socket socket;
    private int clientNumber;
    private AtomicInteger globalCounter;
    
    public CalculatorClientProcess(Socket s, int clientNumber, AtomicInteger globalCounter) {
        this.socket = s;
        this.clientNumber = clientNumber;
        this.globalCounter = globalCounter;
    }
    
    @Override
    public void run() {
        try {
            // Afficher les informations de connexion
            String clientIP = socket.getInetAddress().getHostAddress();
            System.out.println(">>> Client n°" + clientNumber + " connecté - IP: " + clientIP);
            
            // Flux de communication par objets
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            
            // Envoyer un message de bienvenue
            out.writeObject("Bienvenue! Vous êtes le client n°" + clientNumber);
            out.flush();
            
            // Traiter les opérations du client
            Operation operation;
            while ((operation = (Operation) in.readObject()) != null) {
                // Calculer le résultat
                double result = calculate(operation);
                operation.setResult(result);
                
                // Incrémenter le compteur global (accès synchronisé)
                int operationId = globalCounter.incrementAndGet();
                operation.setOperationId(operationId);
                
                // Afficher l'opération côté serveur
                System.out.println("Client " + clientNumber + " - Opération " + operationId + ": " +
                    operation.getOperand1() + " " + operation.getOperator() + " " + 
                    operation.getOperand2() + " = " + result);
                
                // Envoyer le résultat au client
                out.writeObject(operation);
                out.flush();
                
                // Vérifier si le client veut quitter
                if (operation.getOperator() == 'q') {
                    break;
                }
            }
            
            in.close();
            out.close();
            socket.close();
            
            System.out.println(">>> Client n°" + clientNumber + " déconnecté");
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erreur avec le client n°" + clientNumber + ": " + e.getMessage());
        }
    }
    
    private double calculate(Operation op) {
        double op1 = op.getOperand1();
        double op2 = op.getOperand2();
        char operator = op.getOperator();
        
        switch (operator) {
            case '+': return op1 + op2;
            case '-': return op1 - op2;
            case '*': return op1 * op2;
            case '/': 
                if (op2 != 0) return op1 / op2;
                else throw new ArithmeticException("Division par zéro!");
            default: throw new IllegalArgumentException("Opérateur non supporté: " + operator);
        }
    }
}