package com.reservation.client.service;

import com.reservation.common.rmi.ReservationRMI;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Service connector that provides unified access to all remote services.
 * Connects to SOAP, REST, and RMI services.
 */
public class ServiceConnector {
    private static final String SOAP_HOST = "http://localhost:8080";
    private static final String REST_HOST = "http://localhost:8081";
    private static final String RMI_HOST = "localhost";
    private static final int RMI_PORT = 1099;

    private ReservationRMI rmiService;
    private RestClient restClient;

    public ServiceConnector() {
        this.restClient = new RestClient(REST_HOST);
    }

    /**
     * Connect to RMI service.
     */
    public boolean connectRMI() {
        try {
            Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);
            rmiService = (ReservationRMI) registry.lookup("ReservationService");
            System.out.println("[ServiceConnector] Connected to RMI service");
            return true;
        } catch (Exception e) {
            System.err.println("[ServiceConnector] Failed to connect to RMI: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get RMI service.
     */
    public ReservationRMI getRmiService() {
        return rmiService;
    }

    /**
     * Get REST client.
     */
    public RestClient getRestClient() {
        return restClient;
    }

    /**
     * Simple REST client for JAX-RS services.
     */
    public static class RestClient {
        private final String baseUrl;

        public RestClient(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        /**
         * Make GET request.
         */
        public String get(String endpoint) throws Exception {
            java.net.URL url = new java.net.URL(baseUrl + endpoint);
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                try (java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(conn.getInputStream()))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    return response.toString();
                }
            } else {
                throw new Exception("HTTP Error: " + responseCode);
            }
        }

        /**
         * Make DELETE request.
         */
        public String delete(String endpoint) throws Exception {
            java.net.URL url = new java.net.URL(baseUrl + endpoint);
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");
            conn.setRequestProperty("Accept", "application/json");

            int responseCode = conn.getResponseCode();
            try (java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(
                            responseCode >= 400 ? conn.getErrorStream() : conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return response.toString();
            }
        }

        /**
         * Make POST request with JSON body.
         */
        public String post(String endpoint, String jsonBody) throws Exception {
            java.net.URL url = new java.net.URL(baseUrl + endpoint);
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            try (java.io.OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes());
            }

            int responseCode = conn.getResponseCode();
            try (java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(
                            responseCode >= 400 ? conn.getErrorStream() : conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return response.toString();
            }
        }

        /**
         * Make PUT request with JSON body.
         */
        public String put(String endpoint, String jsonBody) throws Exception {
            java.net.URL url = new java.net.URL(baseUrl + endpoint);
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            try (java.io.OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes());
            }

            int responseCode = conn.getResponseCode();
            try (java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(
                            responseCode >= 400 ? conn.getErrorStream() : conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return response.toString();
            }
        }

        public String getBaseUrl() {
            return baseUrl;
        }
    }
}
