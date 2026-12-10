package TCP;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class TCPClient {
    public static final String HOST = "127.0.0.1";

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, TCPServer.PORT)) {
            System.out.println("Connected to server! Type messages anytime ('exit' to quit).\n");

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Thread 1: Continuously listen for messages from the server
            Thread readerThread = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println("\n[Server]: " + serverMessage);
                        System.out.print("[Client - You]: ");
                        if ("exit".equalsIgnoreCase(serverMessage.trim())) {
                            System.out.println("\nServer closed the chat.");
                            break;
                        }
                    }
                } catch (IOException e) {
                    System.out.println("\nDisconnected from server.");
                }
            });
            readerThread.setDaemon(true);
            readerThread.start();

            // Main thread: Let the client type and send messages anytime
            Scanner clientInput = new Scanner(System.in);
            while (true) {
                System.out.print("[Client - You]: ");
                if (!clientInput.hasNextLine()) {
                    break;
                }
                String message = clientInput.nextLine();
                out.println(message);

                if ("exit".equalsIgnoreCase(message.trim())) {
                    break;
                }
            }

            clientInput.close();
        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }

        System.out.println("TCPClient stopped.");
    }
}