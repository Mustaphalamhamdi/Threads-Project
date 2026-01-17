package com.reservation.client.service;

import com.reservation.common.model.*;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * SOAP Client for communicating with JAX-WS services.
 * Uses raw HTTP requests to send SOAP messages.
 */
public class SOAPClient {
    private static final String USER_SERVICE_URL = "http://localhost:8080/soap/user";
    private static final String RESERVATION_SERVICE_URL = "http://localhost:8080/soap/reservation";

    /**
     * Authenticate user via SOAP.
     */
    public User authenticate(String username, String password) throws Exception {
        String soapRequest = createAuthenticateRequest(username, password);
        String response = sendSOAPRequest(USER_SERVICE_URL, soapRequest, "authenticateUser");
        return parseUserFromResponse(response);
    }

    /**
     * Register new user via SOAP.
     */
    public User register(String username, String password, String email, String fullName) throws Exception {
        String soapRequest = createRegisterRequest(username, password, email, fullName);
        String response = sendSOAPRequest(USER_SERVICE_URL, soapRequest, "registerUser");
        return parseUserFromResponse(response);
    }

    /**
     * Create reservation via SOAP.
     */
    public Map<String, Object> createReservation(int userId, int roomId, String title,
                                                   String date, String startTime, String endTime, String notes) throws Exception {
        String soapRequest = createReservationRequest(userId, roomId, title, date, startTime, endTime, notes);
        String response = sendSOAPRequest(RESERVATION_SERVICE_URL, soapRequest, "createReservation");
        return parseReservationResponse(response);
    }

    /**
     * Cancel reservation via SOAP.
     */
    public boolean cancelReservation(int reservationId, int userId) throws Exception {
        String soapRequest = createCancelRequest(reservationId, userId);
        String response = sendSOAPRequest(RESERVATION_SERVICE_URL, soapRequest, "cancelReservation");
        return response.contains("<success>true</success>");
    }

    /**
     * Get user reservations via SOAP.
     */
    public List<Reservation> getUserReservations(int userId) throws Exception {
        String soapRequest = createGetUserReservationsRequest(userId);
        String response = sendSOAPRequest(RESERVATION_SERVICE_URL, soapRequest, "getUserReservations");
        return parseReservationsFromResponse(response);
    }

    // SOAP Request Builders

    private String createAuthenticateRequest(String username, String password) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
                "xmlns:soap=\"http://soap.server.reservation.com/\">" +
                "<soapenv:Body>" +
                "<soap:authenticateUser>" +
                "<username>" + escapeXml(username) + "</username>" +
                "<password>" + escapeXml(password) + "</password>" +
                "</soap:authenticateUser>" +
                "</soapenv:Body>" +
                "</soapenv:Envelope>";
    }

    private String createRegisterRequest(String username, String password, String email, String fullName) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
                "xmlns:soap=\"http://soap.server.reservation.com/\">" +
                "<soapenv:Body>" +
                "<soap:registerUser>" +
                "<username>" + escapeXml(username) + "</username>" +
                "<password>" + escapeXml(password) + "</password>" +
                "<email>" + escapeXml(email) + "</email>" +
                "<fullName>" + escapeXml(fullName) + "</fullName>" +
                "</soap:registerUser>" +
                "</soapenv:Body>" +
                "</soapenv:Envelope>";
    }

    private String createReservationRequest(int userId, int roomId, String title,
                                            String date, String startTime, String endTime, String notes) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
                "xmlns:soap=\"http://soap.server.reservation.com/\">" +
                "<soapenv:Body>" +
                "<soap:createReservation>" +
                "<userId>" + userId + "</userId>" +
                "<roomId>" + roomId + "</roomId>" +
                "<title>" + escapeXml(title) + "</title>" +
                "<date>" + date + "</date>" +
                "<startTime>" + startTime + "</startTime>" +
                "<endTime>" + endTime + "</endTime>" +
                "<notes>" + escapeXml(notes != null ? notes : "") + "</notes>" +
                "</soap:createReservation>" +
                "</soapenv:Body>" +
                "</soapenv:Envelope>";
    }

    private String createCancelRequest(int reservationId, int userId) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
                "xmlns:soap=\"http://soap.server.reservation.com/\">" +
                "<soapenv:Body>" +
                "<soap:cancelReservation>" +
                "<reservationId>" + reservationId + "</reservationId>" +
                "<userId>" + userId + "</userId>" +
                "</soap:cancelReservation>" +
                "</soapenv:Body>" +
                "</soapenv:Envelope>";
    }

    private String createGetUserReservationsRequest(int userId) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
                "xmlns:soap=\"http://soap.server.reservation.com/\">" +
                "<soapenv:Body>" +
                "<soap:getUserReservations>" +
                "<userId>" + userId + "</userId>" +
                "</soap:getUserReservations>" +
                "</soapenv:Body>" +
                "</soapenv:Envelope>";
    }

    /**
     * Send SOAP request and get response.
     */
    private String sendSOAPRequest(String serviceUrl, String soapRequest, String action) throws Exception {
        URL url = new URL(serviceUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
        conn.setRequestProperty("SOAPAction", action);
        conn.setDoOutput(true);

        // Send request
        try (OutputStream os = conn.getOutputStream()) {
            os.write(soapRequest.getBytes(StandardCharsets.UTF_8));
        }

        // Read response
        int responseCode = conn.getResponseCode();
        InputStream is = responseCode >= 400 ? conn.getErrorStream() : conn.getInputStream();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            if (responseCode >= 400) {
                // Parse error message from SOAP fault
                String errorMsg = extractValue(response.toString(), "faultstring");
                if (errorMsg == null) {
                    errorMsg = extractValue(response.toString(), "message");
                }
                throw new Exception(errorMsg != null ? errorMsg : "SOAP Error: " + responseCode);
            }

            return response.toString();
        }
    }

    // Response Parsers

    private User parseUserFromResponse(String response) throws Exception {
        if (!response.contains("<success>true</success>")) {
            String message = extractValue(response, "message");
            throw new Exception(message != null ? message : "Operation failed");
        }

        User user = new User();
        user.setId(extractIntValue(response, "id"));
        user.setUsername(extractValue(response, "username"));
        user.setEmail(extractValue(response, "email"));
        user.setFullName(extractValue(response, "fullName"));

        String role = extractValue(response, "role");
        if (role != null) {
            user.setRole(UserRole.valueOf(role));
        }

        return user;
    }

    private Map<String, Object> parseReservationResponse(String response) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", response.contains("<success>true</success>"));
        result.put("message", extractValue(response, "message"));

        if (result.get("success").equals(true)) {
            Reservation res = new Reservation();
            res.setId(extractIntValue(response, "id"));
            res.setRoomId(extractIntValue(response, "roomId"));
            res.setTitle(extractValue(response, "title"));
            result.put("reservation", res);
        }

        return result;
    }

    private List<Reservation> parseReservationsFromResponse(String response) {
        List<Reservation> reservations = new ArrayList<>();
        // Simple parsing - in production use proper XML parser
        String[] parts = response.split("<reservation>");

        for (int i = 1; i < parts.length; i++) {
            String part = parts[i];
            Reservation res = new Reservation();
            res.setId(extractIntValue(part, "id"));
            res.setRoomId(extractIntValue(part, "roomId"));
            res.setTitle(extractValue(part, "title"));
            res.setRoomName(extractValue(part, "roomName"));

            String dateStr = extractValue(part, "reservationDate");
            if (dateStr != null) {
                try {
                    res.setReservationDate(java.sql.Date.valueOf(dateStr));
                } catch (Exception e) {
                    // Ignore parse errors
                }
            }

            String startStr = extractValue(part, "startTime");
            String endStr = extractValue(part, "endTime");
            if (startStr != null) {
                try {
                    res.setStartTime(java.sql.Time.valueOf(startStr.length() == 5 ? startStr + ":00" : startStr));
                } catch (Exception e) {}
            }
            if (endStr != null) {
                try {
                    res.setEndTime(java.sql.Time.valueOf(endStr.length() == 5 ? endStr + ":00" : endStr));
                } catch (Exception e) {}
            }

            String status = extractValue(part, "status");
            if (status != null) {
                try {
                    res.setStatus(ReservationStatus.valueOf(status));
                } catch (Exception e) {
                    res.setStatus(ReservationStatus.ACTIVE);
                }
            }

            reservations.add(res);
        }

        return reservations;
    }

    // Utility methods

    private String extractValue(String xml, String tagName) {
        int start = xml.indexOf("<" + tagName + ">");
        if (start == -1) return null;
        start += tagName.length() + 2;
        int end = xml.indexOf("</" + tagName + ">", start);
        if (end == -1) return null;
        return xml.substring(start, end);
    }

    private int extractIntValue(String xml, String tagName) {
        String value = extractValue(xml, tagName);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }

    private String escapeXml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
