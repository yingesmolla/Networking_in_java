package UDP;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicReference;

public class UDPServer {
    public static final int SERVER_PORT = 5051;
    public static final int DEFAULT_CLIENT_PORT = 5052;

    public static void main(String[] args) {
        System.out.println("UDPServer listening on port " + SERVER_PORT + "...");
        System.out.println("You can type and send messages anytime ('exit' to quit).\n");

        AtomicReference<InetAddress> clientAddress = new AtomicReference<>();
        AtomicReference<Integer> clientPort = new AtomicReference<>(DEFAULT_CLIENT_PORT);

        try {
            clientAddress.set(InetAddress.getByName("127.0.0.1"));
        } catch (IOException e) {
            System.err.println("Address resolution error: " + e.getMessage());
            return;
        }

        try (DatagramSocket socket = new DatagramSocket(SERVER_PORT)) {
            // Thread 1: Continuously listen for incoming UDP packets from the client
            Thread receiverThread = new Thread(() -> {
                byte[] buffer = new byte[1024];
                while (!socket.isClosed()) {
                    try {
                        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                        socket.receive(packet);

                        // Update target client address & port from the sender packet
                        clientAddress.set(packet.getAddress());
                        clientPort.set(packet.getPort());

                        String message = new String(
                                packet.getData(),
                                0,
                                packet.getLength(),
                                StandardCharsets.UTF_8
                        );

                        System.out.println("\n[Client]: " + message);
                        System.out.print("[Server - You]: ");

                        if ("exit".equalsIgnoreCase(message.trim())) {
                            System.out.println("\nClient sent 'exit'.");
                            break;
                        }
                    } catch (IOException e) {
                        if (!socket.isClosed()) {
                            System.err.println("\nReceive error: " + e.getMessage());
                        }
                        break;
                    }
                }
            });
            receiverThread.setDaemon(true);
            receiverThread.start();

            // Main thread: Send UDP packets whenever the server user types a message
            Scanner serverInput = new Scanner(System.in);
            while (true) {
                System.out.print("[Server - You]: ");
                if (!serverInput.hasNextLine()) {
                    break;
                }
                String reply = serverInput.nextLine();
                byte[] data = reply.getBytes(StandardCharsets.UTF_8);

                DatagramPacket outPacket = new DatagramPacket(
                        data,
                        data.length,
                        clientAddress.get(),
                        clientPort.get()
                );
                socket.send(outPacket);

                if ("exit".equalsIgnoreCase(reply.trim())) {
                    break;
                }
            }

            serverInput.close();
        } catch (IOException e) {
            System.err.println("Server socket error: " + e.getMessage());
        }

        System.out.println("UDPServer stopped.");
    }
}