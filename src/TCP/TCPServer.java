package TCP;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class TCPServer {
    public static final int PORT = 5050;

    public static void main(String[] args) {
        System.out.println("TCPServer started on port " + PORT + ". Waiting for client...");

        try (
                ServerSocket serverSocket = new ServerSocket(PORT);
                Socket clientSocket = serverSocket.accept()
        ) {
            System.out.println("Client connected: " + clientSocket.getRemoteSocketAddress());
            System.out.println("You can type and send messages anytime ('exit' to quit).\n");

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())
            );
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);

            // Thread 1: Continuously listen for messages from the client
            Thread readerThread = new Thread(() -> {
                try {
                    String clientMessage;
                    while ((clientMessage = in.readLine()) != null) {
                        System.out.println("\n[Client]: " + clientMessage);
                        System.out.print("[Server - You]: ");
                        if ("exit".equalsIgnoreCase(clientMessage.trim())) {
                            System.out.println("\nClient disconnected.");
                            break;
                        }
                    }
                } catch (IOException e) {
                    System.out.println("\nClient connection closed.");
                }
            });
            readerThread.setDaemon(true);
            readerThread.start();

            // Main thread: Let the server type and send messages whenever desired
            Scanner serverInput = new Scanner(System.in);
            while (true) {
                System.out.print("[Server - You]: ");
                if (!serverInput.hasNextLine()) {
                    break;
                }
                String reply = serverInput.nextLine();
                out.println(reply);

                if ("exit".equalsIgnoreCase(reply.trim())) {
                    break;
                }
            }

            serverInput.close();
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }

        System.out.println("TCPServer stopped.");
    }
}