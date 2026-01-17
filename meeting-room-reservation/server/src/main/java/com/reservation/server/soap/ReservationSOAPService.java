package com.reservation.server.soap;

import com.reservation.common.model.Reservation;
import com.reservation.common.model.Room;
import com.reservation.common.model.User;
import com.reservation.server.dao.RoomDAO;
import com.reservation.server.dao.UserDAO;
import com.reservation.server.service.ReservationService;
import com.reservation.server.socket.NotificationServer;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

/**
 * JAX-WS SOAP Service for reservation operations.
 * Handles creating, cancelling, and querying reservations.
 */
@WebService(serviceName = "ReservationService", targetNamespace = "http://soap.server.reservation.com/")
public class ReservationSOAPService {
    private final ReservationService reservationService;
    private final RoomDAO roomDAO;
    private final UserDAO userDAO;

    public ReservationSOAPService() {
        this.reservationService = new ReservationService();
        this.roomDAO = new RoomDAO();
        this.userDAO = new UserDAO();
    }

    public void setNotificationServer(NotificationServer server) {
        this.reservationService.setNotificationServer(server);
    }

    /**
     * Create a new reservation.
     */
    @WebMethod
    public ReservationResponse createReservation(
            @WebParam(name = "userId") int userId,
            @WebParam(name = "roomId") int roomId,
            @WebParam(name = "title") String title,
            @WebParam(name = "date") String dateStr,
            @WebParam(name = "startTime") String startTimeStr,
            @WebParam(name = "endTime") String endTimeStr,
            @WebParam(name = "notes") String notes) {

        ReservationResponse response = new ReservationResponse();

        try {
            // Parse date and time
            Date date = Date.valueOf(dateStr);
            Time startTime = Time.valueOf(startTimeStr + ":00");
            Time endTime = Time.valueOf(endTimeStr + ":00");

            // Validate user exists
            User user = userDAO.findById(userId);
            if (user == null) {
                response.setSuccess(false);
                response.setMessage("User not found");
                return response;
            }

            // Validate room exists
            Room room = roomDAO.findById(roomId);
            if (room == null) {
                response.setSuccess(false);
                response.setMessage("Room not found");
                return response;
            }

            // Create reservation
            Reservation reservation = reservationService.createReservation(
                    userId, roomId, title, date, startTime, endTime, notes);

            response.setSuccess(true);
            response.setMessage("Reservation created successfully");
            response.setReservation(reservation);

        } catch (ReservationService.ReservationConflictException e) {
            response.setSuccess(false);
            response.setMessage("Conflict: " + e.getMessage());
            response.setConflicts(e.getConflictingReservations());

            // Get suggested time slots
            try {
                Date date = Date.valueOf(dateStr);
                List<String> suggestions = reservationService.getSuggestedTimeSlots(roomId, date);
                response.setSuggestedTimeSlots(suggestions);
            } catch (Exception ex) {
                // Ignore suggestion errors
            }

        } catch (IllegalArgumentException e) {
            response.setSuccess(false);
            response.setMessage("Invalid input: " + e.getMessage());
        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Cancel a reservation.
     */
    @WebMethod
    public ReservationResponse cancelReservation(
            @WebParam(name = "reservationId") int reservationId,
            @WebParam(name = "userId") int userId) {

        ReservationResponse response = new ReservationResponse();

        try {
            User user = userDAO.findById(userId);
            if (user == null) {
                response.setSuccess(false);
                response.setMessage("User not found");
                return response;
            }

            boolean isAdmin = user.isAdmin();
            boolean cancelled = reservationService.cancelReservation(reservationId, userId, isAdmin);

            if (cancelled) {
                response.setSuccess(true);
                response.setMessage("Reservation cancelled successfully");
            } else {
                response.setSuccess(false);
                response.setMessage("Reservation not found or already cancelled");
            }

        } catch (SecurityException e) {
            response.setSuccess(false);
            response.setMessage(e.getMessage());
        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Get reservation details by ID.
     */
    @WebMethod
    public ReservationResponse getReservationDetails(@WebParam(name = "reservationId") int reservationId) {
        ReservationResponse response = new ReservationResponse();

        try {
            Reservation reservation = reservationService.getReservation(reservationId);

            if (reservation != null) {
                response.setSuccess(true);
                response.setMessage("Reservation found");
                response.setReservation(reservation);
            } else {
                response.setSuccess(false);
                response.setMessage("Reservation not found");
            }

        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Get all reservations for a user.
     */
    @WebMethod
    public ReservationsListResponse getUserReservations(@WebParam(name = "userId") int userId) {
        ReservationsListResponse response = new ReservationsListResponse();

        try {
            List<Reservation> reservations = reservationService.getUserReservations(userId);
            response.setSuccess(true);
            response.setMessage("Reservations retrieved successfully");
            response.setReservations(reservations);

        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Get all reservations (admin only).
     */
    @WebMethod
    public ReservationsListResponse getAllReservations(@WebParam(name = "adminUserId") int adminUserId) {
        ReservationsListResponse response = new ReservationsListResponse();

        try {
            User admin = userDAO.findById(adminUserId);

            if (admin == null || !admin.isAdmin()) {
                response.setSuccess(false);
                response.setMessage("Admin access required");
                return response;
            }

            List<Reservation> reservations = reservationService.getAllReservations();
            response.setSuccess(true);
            response.setMessage("All reservations retrieved successfully");
            response.setReservations(reservations);

        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Get reservations for a specific room and date.
     */
    @WebMethod
    public ReservationsListResponse getRoomReservations(
            @WebParam(name = "roomId") int roomId,
            @WebParam(name = "date") String dateStr) {

        ReservationsListResponse response = new ReservationsListResponse();

        try {
            Date date = Date.valueOf(dateStr);
            List<Reservation> reservations = reservationService.getRoomReservations(roomId, date);
            response.setSuccess(true);
            response.setMessage("Room reservations retrieved successfully");
            response.setReservations(reservations);

        } catch (IllegalArgumentException e) {
            response.setSuccess(false);
            response.setMessage("Invalid date format. Use yyyy-MM-dd");
        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    // Response wrapper classes
    public static class ReservationResponse {
        private boolean success;
        private String message;
        private Reservation reservation;
        private List<Reservation> conflicts;
        private List<String> suggestedTimeSlots;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Reservation getReservation() { return reservation; }
        public void setReservation(Reservation reservation) { this.reservation = reservation; }
        public List<Reservation> getConflicts() { return conflicts; }
        public void setConflicts(List<Reservation> conflicts) { this.conflicts = conflicts; }
        public List<String> getSuggestedTimeSlots() { return suggestedTimeSlots; }
        public void setSuggestedTimeSlots(List<String> suggestedTimeSlots) { this.suggestedTimeSlots = suggestedTimeSlots; }
    }

    public static class ReservationsListResponse {
        private boolean success;
        private String message;
        private List<Reservation> reservations;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public List<Reservation> getReservations() { return reservations; }
        public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }
    }
}
