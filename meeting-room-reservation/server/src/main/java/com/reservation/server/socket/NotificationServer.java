package com.reservation.server.socket;

import com.reservation.common.dto.NotificationMessage;
import com.reservation.common.dto.NotificationMessage.NotificationType;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * TCP Socket Server for real-time notifications.
 * Manages connected clients and broadcasts reservation events.
 */
public class NotificationServer implements Runnable {
    private static final int DEFAULT_PORT = 9000;
    private final int port;
    private ServerSocket serverSocket;
    private volatile boolean running;
    private final Map<String, ClientHandler> connectedClients;
    private final ExecutorService clientExecutor;

    public NotificationServer() {
        this(DEFAULT_PORT);
    }

    public NotificationServer(int port) {
        this.port = port;
        this.connectedClients = new ConcurrentHashMap<>();
        this.clientExecutor = Executors.newCachedThreadPool();
    }

    /**
     * Start the notification server.
     */
    public void start() {
        running = true;
        Thread serverThread = new Thread(this, "NotificationServer");
        serverThread.setDaemon(true);
        serverThread.start();
    }

    /**
     * Stop the notification server.
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("[NotificationServer] Error closing server socket: " + e.getMessage());
        }

        // Close all client connections
        for (ClientHandler client : connectedClients.values()) {
            client.close();
        }
        connectedClients.clear();
        clientExecutor.shutdown();
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("[NotificationServer] Started on port " + port);

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    String clientId = UUID.randomUUID().toString().substring(0, 8);

                    ClientHandler handler = new ClientHandler(clientSocket, clientId);
                    connectedClients.put(clientId, handler);
                    clientExecutor.submit(handler);

                    System.out.println("[NotificationServer] Client connected: " + clientId +
                            " (Total: " + connectedClients.size() + ")");

                } catch (SocketException e) {
                    if (running) {
                        System.err.println("[NotificationServer] Socket error: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[NotificationServer] Failed to start: " + e.getMessage());
        }
    }

    /**
     * Broadcast a message to all connected clients.
     */
    public void broadcast(NotificationMessage message) {
        String json = message.toJson();
        System.out.println("[NotificationServer] Broadcasting: " + json);

        List<String> disconnectedClients = new ArrayList<>();

        for (Map.Entry<String, ClientHandler> entry : connectedClients.entrySet()) {
            try {
                entry.getValue().sendMessage(json);
            } catch (IOException e) {
                disconnectedClients.add(entry.getKey());
            }
        }

        // Remove disconnected clients
        for (String clientId : disconnectedClients) {
            removeClient(clientId);
        }
    }

    /**
     * Broadcast room booked notification.
     */
    public void broadcastRoomBooked(int roomId, String roomName, String timeSlot) {
        NotificationMessage msg = new NotificationMessage(
                NotificationType.ROOM_BOOKED,
                roomId,
                roomName,
                "Room '" + roomName + "' has been booked for " + timeSlot
        );
        msg.setReservationId(0);
        broadcast(msg);
    }

    /**
     * Broadcast room cancellation notification.
     */
    public void broadcastRoomCancelled(int roomId, String roomName, String date) {
        NotificationMessage msg = new NotificationMessage(
                NotificationType.ROOM_CANCELLED,
                roomId,
                roomName,
                "Reservation cancelled for '" + roomName + "' on " + date
        );
        broadcast(msg);
    }

    /**
     * Broadcast availability update notification.
     */
    public void broadcastAvailabilityUpdate(int roomId) {
        NotificationMessage msg = new NotificationMessage(
                NotificationType.AVAILABILITY_UPDATE,
                "Room availability has been updated"
        );
        msg.setRoomId(roomId);
        broadcast(msg);
    }

    /**
     * Send system message to all clients.
     */
    public void broadcastSystemMessage(String message) {
        NotificationMessage msg = new NotificationMessage(
                NotificationType.SYSTEM_MESSAGE,
                message
        );
        broadcast(msg);
    }

    /**
     * Get number of connected clients.
     */
    public int getConnectedClientCount() {
        return connectedClients.size();
    }

    /**
     * Remove a client from the connected list.
     */
    private void removeClient(String clientId) {
        ClientHandler handler = connectedClients.remove(clientId);
        if (handler != null) {
            handler.close();
            System.out.println("[NotificationServer] Client disconnected: " + clientId +
                    " (Total: " + connectedClients.size() + ")");
        }
    }

    /**
     * Handler for individual client connections.
     */
    private class ClientHandler implements Runnable {
        private final Socket socket;
        private final String clientId;
        private PrintWriter out;
        private BufferedReader in;
        private volatile boolean connected;

        public ClientHandler(Socket socket, String clientId) {
            this.socket = socket;
            this.clientId = clientId;
            this.connected = true;
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Send welcome message
                sendMessage(new NotificationMessage(
                        NotificationType.SYSTEM_MESSAGE,
                        "Connected to notification server"
                ).toJson());

                // Keep connection alive and listen for heartbeats
                while (connected && !socket.isClosed()) {
                    try {
                        // Set a timeout for reading
                        socket.setSoTimeout(30000); // 30 second timeout
                        String line = in.readLine();

                        if (line == null) {
                            // Client disconnected
                            break;
                        }

                        // Handle ping/pong for keepalive
                        if (line.equals("PING")) {
                            sendMessage("PONG");
                        }

                    } catch (SocketTimeoutException e) {
                        // Send keepalive
                        try {
                            sendMessage(new NotificationMessage(
                                    NotificationType.SYSTEM_MESSAGE,
                                    "keepalive"
                            ).toJson());
                        } catch (IOException ex) {
                            break;
                        }
                    }
                }

            } catch (IOException e) {
                // Connection error
            } finally {
                removeClient(clientId);
            }
        }

        public synchronized void sendMessage(String message) throws IOException {
            if (out != null && connected) {
                out.println(message);
                if (out.checkError()) {
                    throw new IOException("Failed to send message");
                }
            }
        }

        public void close() {
            connected = false;
            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                // Ignore close errors
            }
        }
    }
}
