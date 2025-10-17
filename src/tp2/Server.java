package tp2;
import java.io.*;
import java.net.*;
import java.util.regex.*;
public class Server {
    private static final int PORT = 12345;
    private static final Pattern OP_PATTERN = Pattern.compile("^\\s*(-?\\d+)\\s*([+\\-*/])\\s*(-?\\d+)\\s*$");

    public static void main(String[] args) {
        System.out.println("Serveur démarré sur le port " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                System.out.println("En attente d'un client...");
                Socket client = serverSocket.accept();
                System.out.println("Client connecté : " + client.getInetAddress());
                new Thread(() -> handleClient(client)).start();
            }
        } catch (IOException e) {
            System.err.println("Erreur serveur : " + e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        try (
            Socket s = socket;
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            PrintWriter out = new PrintWriter(s.getOutputStream(), true)
        ) {
            out.println("WELCOME");
            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.equalsIgnoreCase("exit")) {
                    out.println("BYE");
                    break;
                }
                String response = processOperation(line);
                out.println(response);
            }
            System.out.println("Client déconnecté : " + s.getInetAddress());
        } catch (IOException e) {
            System.err.println("Erreur client : " + e.getMessage());
        }
    }
    private static String processOperation(String op) {
        Matcher m = OP_PATTERN.matcher(op);
        if (!m.matches()) {
            return "ERROR: Syntaxe incorrecte. Format attendu: entier opérateur entier (ex: 55 * 25)";
        }
        try {
            long a = Long.parseLong(m.group(1));
            String operator = m.group(2);
            long b = Long.parseLong(m.group(3));

            switch (operator) {
                case "+":
                    return "RESULT: " + (a + b);
                case "-":
                    return "RESULT: " + (a - b);
                case "*":
                    return "RESULT: " + (a * b);
                case "/":
                    if (b == 0) return "ERROR: Division par zéro";
                    if (a % b == 0) return "RESULT: " + (a / b);
                    double res = (double) a / (double) b;
                    return "RESULT: " + res;
                default:
                    return "ERROR: Opérateur non supporté";
            }
        } catch (NumberFormatException e) {
            return "ERROR: Nombre trop grand ou invalide";
        } catch (ArithmeticException e) {
            return "ERROR: Erreur arithmétique: " + e.getMessage();
        }
    }
}
