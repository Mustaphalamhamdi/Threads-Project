package com.reservation.client.socket;

import com.reservation.common.dto.NotificationMessage;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * TCP Socket Client for receiving real-time notifications.
 */
public class NotificationClient implements Runnable {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 9000;

    private final String host;
    private final int port;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private volatile boolean connected;
    private final List<NotificationListener> listeners;
    private final ScheduledExecutorService heartbeatExecutor;

    public NotificationClient() {
        this(DEFAULT_HOST, DEFAULT_PORT);
    }

    public NotificationClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.listeners = new CopyOnWriteArrayList<>();
        this.heartbeatExecutor = Executors.newSingleThreadScheduledExecutor();
    }

    /**
     * Connect to the notification server.
     */
    public boolean connect() {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            connected = true;

            // Start receiver thread
            Thread receiverThread = new Thread(this, "NotificationReceiver");
            receiverThread.setDaemon(true);
            receiverThread.start();

            // Start heartbeat
            heartbeatExecutor.scheduleAtFixedRate(this::sendHeartbeat, 15, 15, TimeUnit.SECONDS);

            System.out.println("[NotificationClient] Connected to " + host + ":" + port);
            return true;

        } catch (IOException e) {
            System.err.println("[NotificationClient] Failed to connect: " + e.getMessage());
            return false;
        }
    }

    /**
     * Disconnect from the notification server.
     */
    public void disconnect() {
        connected = false;
        heartbeatExecutor.shutdown();

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            // Ignore
        }

        System.out.println("[NotificationClient] Disconnected");
    }

    /**
     * Check if connected.
     */
    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }

    /**
     * Add a notification listener.
     */
    public void addListener(NotificationListener listener) {
        listeners.add(listener);
    }

    /**
     * Remove a notification listener.
     */
    public void removeListener(NotificationListener listener) {
        listeners.remove(listener);
    }

    /**
     * Send heartbeat to keep connection alive.
     */
    private void sendHeartbeat() {
        if (connected && out != null) {
            out.println("PING");
        }
    }

    @Override
    public void run() {
        try {
            while (connected && !socket.isClosed()) {
                String line = in.readLine();

                if (line == null) {
                    // Server disconnected
                    break;
                }

                // Skip PONG responses
                if (line.equals("PONG")) {
                    continue;
                }

                // Parse notification
                try {
                    NotificationMessage message = NotificationMessage.fromJson(line);
                    notifyListeners(message);
                } catch (Exception e) {
                    System.err.println("[NotificationClient] Failed to parse message: " + line);
                }
            }
        } catch (IOException e) {
            if (connected) {
                System.err.println("[NotificationClient] Connection error: " + e.getMessage());
            }
        } finally {
            connected = false;
            notifyDisconnected();
        }
    }

    /**
     * Notify all listeners of a received message.
     */
    private void notifyListeners(NotificationMessage message) {
        for (NotificationListener listener : listeners) {
            try {
                listener.onNotification(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Notify all listeners of disconnection.
     */
    private void notifyDisconnected() {
        for (NotificationListener listener : listeners) {
            try {
                listener.onDisconnected();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Interface for notification listeners.
     */
    public interface NotificationListener {
        void onNotification(NotificationMessage message);
        void onDisconnected();
    }
}
