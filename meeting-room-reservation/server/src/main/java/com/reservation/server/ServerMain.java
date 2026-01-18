package com.reservation.server;

import com.reservation.common.rmi.ReservationRMI;
import com.reservation.server.dao.DatabaseConnection;
import com.reservation.server.rest.AuthResource;
import com.reservation.server.rest.CORSFilter;
import com.reservation.server.rest.ReservationResource;
import com.reservation.server.rest.RoomResource;
import com.reservation.server.rmi.ReservationRMIImpl;
import com.reservation.server.soap.ReservationSOAPService;
import com.reservation.server.soap.UserSOAPService;
import com.reservation.server.socket.NotificationServer;

import javax.xml.ws.Endpoint;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

/**
 * Main entry point for the server application.
 * Starts all services: SOAP, REST, RMI, and TCP Socket.
 */
public class ServerMain {
    // Configuration
    private static final String SOAP_USER_URL = "http://localhost:8080/soap/user";
    private static final String SOAP_RESERVATION_URL = "http://localhost:8080/soap/reservation";
    private static final String REST_BASE_URL = "http://localhost:8081/api/";
    private static final int RMI_PORT = 1099;
    private static final int SOCKET_PORT = 9000;

    private static NotificationServer notificationServer;
    private static Endpoint userSoapEndpoint;
    private static Endpoint reservationSoapEndpoint;
    private static HttpServer restServer;
    private static Registry rmiRegistry;

    public static void main(String[] args) {
        printBanner();

        // Test database connection
        System.out.println("\n[1/5] Testing database connection...");
        if (!testDatabaseConnection()) {
            System.err.println("ERROR: Cannot connect to database!");
            System.err.println("Please ensure MySQL is running and the database is created.");
            System.err.println("Run the schema.sql script: mysql -u root -p < database/schema.sql");
            return;
        }
        System.out.println("      Database connection: OK");

        // Start Notification Server (TCP Socket)
        System.out.println("\n[2/5] Starting TCP Socket Notification Server...");
        startNotificationServer();
        System.out.println("      Notification Server started on port " + SOCKET_PORT);

        // Start SOAP Services
        System.out.println("\n[3/5] Starting JAX-WS SOAP Services...");
        startSOAPServices();
        System.out.println("      User SOAP Service: " + SOAP_USER_URL + "?wsdl");
        System.out.println("      Reservation SOAP Service: " + SOAP_RESERVATION_URL + "?wsdl");

        // Start REST Services
        System.out.println("\n[4/5] Starting JAX-RS REST Services...");
        startRESTServices();
        System.out.println("      REST API Base URL: " + REST_BASE_URL + "api");

        // Start RMI Service
        System.out.println("\n[5/5] Starting RMI Service...");
        startRMIService();
        System.out.println("      RMI Registry on port " + RMI_PORT);

        // Print summary
        printSummary();

        // Wait for shutdown
        System.out.println("\nPress ENTER to stop the server...");
        new Scanner(System.in).nextLine();

        shutdown();
    }

    private static void printBanner() {
        System.out.println("=====================================================");
        System.out.println("   ROOM RESERVATION SYSTEM - SERVER");
        System.out.println("   Distributed Systems Project 2025-2026");
        System.out.println("=====================================================");
    }

    private static boolean testDatabaseConnection() {
        try {
            return DatabaseConnection.getInstance().testConnection();
        } catch (Exception e) {
            System.err.println("Database error: " + e.getMessage());
            return false;
        }
    }

    private static void startNotificationServer() {
        notificationServer = new NotificationServer(SOCKET_PORT);
        notificationServer.start();
    }

    private static void startSOAPServices() {
        try {
            // User SOAP Service
            UserSOAPService userService = new UserSOAPService();
            userSoapEndpoint = Endpoint.publish(SOAP_USER_URL, userService);

            // Reservation SOAP Service
            ReservationSOAPService reservationService = new ReservationSOAPService();
            reservationService.setNotificationServer(notificationServer);
            reservationSoapEndpoint = Endpoint.publish(SOAP_RESERVATION_URL, reservationService);

        } catch (Exception e) {
            System.err.println("Failed to start SOAP services: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void startRESTServices() {
        try {
            // Set notification server for REST resources
            ReservationResource.setNotificationServer(notificationServer);

            // Configure Jersey with CORS and JSON support
            ResourceConfig config = new ResourceConfig();
            config.register(RoomResource.class);
            config.register(ReservationResource.class);
            config.register(AuthResource.class);
            config.register(CORSFilter.class);
            config.register(JacksonFeature.class);

            // Start Grizzly HTTP server
            restServer = GrizzlyHttpServerFactory.createHttpServer(
                    URI.create(REST_BASE_URL), config);

        } catch (Exception e) {
            System.err.println("Failed to start REST services: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void startRMIService() {
        try {
            // Create RMI registry
            rmiRegistry = LocateRegistry.createRegistry(RMI_PORT);

            // Create and bind the RMI service
            ReservationRMI rmiService = new ReservationRMIImpl(notificationServer);
            rmiRegistry.rebind("ReservationService", rmiService);

        } catch (Exception e) {
            System.err.println("Failed to start RMI service: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printSummary() {
        System.out.println("\n=====================================================");
        System.out.println("   ALL SERVICES STARTED SUCCESSFULLY!");
        System.out.println("=====================================================");
        System.out.println("\nService URLs:");
        System.out.println("  SOAP User Service:        " + SOAP_USER_URL);
        System.out.println("  SOAP Reservation Service: " + SOAP_RESERVATION_URL);
        System.out.println("  REST API:                 " + REST_BASE_URL);
        System.out.println("  RMI Registry:             localhost:" + RMI_PORT);
        System.out.println("  TCP Notifications:        localhost:" + SOCKET_PORT);
        System.out.println("\nWeb Interface:");
        System.out.println("  Run ./run-client.sh in another terminal");
        System.out.println("  Then open: http://localhost:3000");
        System.out.println("\nAvailable REST Endpoints:");
        System.out.println("  GET    /api/rooms                    - List all rooms");
        System.out.println("  GET    /api/rooms/{id}               - Get room details");
        System.out.println("  POST   /api/rooms                    - Create room (admin)");
        System.out.println("  PUT    /api/rooms/{id}               - Update room (admin)");
        System.out.println("  DELETE /api/rooms/{id}               - Delete room (admin)");
        System.out.println("  GET    /api/rooms/{id}/availability  - Check availability");
        System.out.println("  GET    /api/reservations             - Get user reservations");
        System.out.println("  GET    /api/reservations/all         - Get all (admin)");
        System.out.println("  PUT    /api/reservations/{id}        - Modify reservation");
        System.out.println("  DELETE /api/reservations/{id}        - Cancel reservation");
        System.out.println("\nDefault Login Credentials:");
        System.out.println("  Admin: admin / admin123");
        System.out.println("  User:  user / user123");
        System.out.println("=====================================================");
    }

    private static void shutdown() {
        System.out.println("\nShutting down services...");

        try {
            if (userSoapEndpoint != null) {
                userSoapEndpoint.stop();
                System.out.println("  SOAP User Service stopped");
            }
            if (reservationSoapEndpoint != null) {
                reservationSoapEndpoint.stop();
                System.out.println("  SOAP Reservation Service stopped");
            }
            if (restServer != null) {
                restServer.shutdown();
                System.out.println("  REST Server stopped");
            }
            if (notificationServer != null) {
                notificationServer.stop();
                System.out.println("  Notification Server stopped");
            }
            if (rmiRegistry != null) {
                java.rmi.server.UnicastRemoteObject.unexportObject(rmiRegistry, true);
                System.out.println("  RMI Registry stopped");
            }
            DatabaseConnection.getInstance().close();
            System.out.println("  Database connection closed");

        } catch (Exception e) {
            System.err.println("Error during shutdown: " + e.getMessage());
        }

        System.out.println("\nServer stopped.");
    }
}
