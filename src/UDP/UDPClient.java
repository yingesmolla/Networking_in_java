package UDP;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class UDPClient {
    public static final String SERVER_HOST = "127.0.0.1";
    public static final int CLIENT_PORT = 5052;

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket(CLIENT_PORT)) {
            InetAddress serverAddress = InetAddress.getByName(SERVER_HOST);

            System.out.println("UDPClient ready on port " + CLIENT_PORT + " (target server port " + UDPServer.SERVER_PORT + ").");
            System.out.println("Type messages anytime ('exit' to quit).\n");

            // Thread 1: Continuously listen for incoming UDP packets from the server
            Thread receiverThread = new Thread(() -> {
                byte[] buffer = new byte[1024];
                while (!socket.isClosed()) {
                    try {
                        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                        socket.receive(packet);

                        String serverMessage = new String(
                                packet.getData(),
                                0,
                                packet.getLength(),
                                StandardCharsets.UTF_8
                        );

                        System.out.println("\n[Server]: " + serverMessage);
                        System.out.print("[Client - You]: ");

                        if ("exit".equalsIgnoreCase(serverMessage.trim())) {
                            System.out.println("\nServer sent 'exit'.");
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

            // Main thread: Send UDP packets whenever the client user types a message
            Scanner clientInput = new Scanner(System.in);
            while (true) {
                System.out.print("[Client - You]: ");
                if (!clientInput.hasNextLine()) {
                    break;
                }
                String message = clientInput.nextLine();
                byte[] data = message.getBytes(StandardCharsets.UTF_8);

                DatagramPacket outPacket = new DatagramPacket(
                        data,
                        data.length,
                        serverAddress,
                        UDPServer.SERVER_PORT
                );
                socket.send(outPacket);

                if ("exit".equalsIgnoreCase(message.trim())) {
                    break;
                }
            }

            clientInput.close();
        } catch (IOException e) {
            System.err.println("Client socket error: " + e.getMessage());
        }

        System.out.println("UDPClient stopped.");
    }
}