package tp2;

import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.util.regex.*;

public class Client {
 private static final String HOST = "localhost";
 private static final int PORT = 12345;
 private static final Pattern OP_PATTERN = Pattern.compile("^\\s*-?\\d+\\s*[+\\-*/]\\s*-?\\d+\\s*$");

 public static void main(String[] args) {
     try (Socket socket = new Socket(HOST, PORT);
          BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
          PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
          Scanner sc = new Scanner(System.in)) {
         String welcome = in.readLine();
         if (welcome != null) System.out.println("Serveur: " + welcome);

         System.out.println("Tape une opération (ex: 55 * 25). Tape 'exit' pour quitter.");
         while (true) {
             System.out.print("> ");
             String input = sc.nextLine().trim();
             if (input.equalsIgnoreCase("exit")) {
                 out.println("exit");
                 String srv = in.readLine();
                 System.out.println("Serveur: " + srv);
                 break;
             }
             if (!OP_PATTERN.matcher(input).matches()) {
                 System.out.println("Format invalide. Exemple valide : 55 * 25");
                 continue;
             }
             out.println(input); 
             String response = in.readLine(); 
             if (response == null) {
                 System.out.println("Connexion fermée par le serveur.");
                 break;
             }
             System.out.println("Serveur: " + response);
         }
     } catch (UnknownHostException e) {
         System.err.println("Hôte inconnu: " + e.getMessage());
     } catch (IOException e) {
         System.err.println("Erreur E/S: " + e.getMessage());
     }
 }
}
