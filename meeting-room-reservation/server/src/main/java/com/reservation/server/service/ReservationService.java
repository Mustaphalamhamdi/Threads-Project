package com.reservation.server.service;

import com.reservation.common.model.Reservation;
import com.reservation.common.model.ReservationStatus;
import com.reservation.common.model.Room;
import com.reservation.server.dao.ReservationDAO;
import com.reservation.server.dao.RoomDAO;
import com.reservation.server.socket.NotificationServer;

import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

/**
 * Business logic service for reservation operations.
 * Handles conflict detection and notifications.
 */
public class ReservationService {
    private final ReservationDAO reservationDAO;
    private final RoomDAO roomDAO;
    private NotificationServer notificationServer;

    public ReservationService() {
        this.reservationDAO = new ReservationDAO();
        this.roomDAO = new RoomDAO();
    }

    public void setNotificationServer(NotificationServer notificationServer) {
        this.notificationServer = notificationServer;
    }

    /**
     * Create a new reservation with conflict checking.
     */
    public synchronized Reservation createReservation(int userId, int roomId, String title,
                                                       Date date, Time startTime, Time endTime, String notes)
            throws SQLException, ReservationConflictException {

        // Validate times
        if (startTime.after(endTime) || startTime.equals(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        // Check for conflicts
        if (reservationDAO.hasConflict(roomId, date, startTime, endTime)) {
            List<Reservation> conflicts = reservationDAO.findByRoomAndDate(roomId, date);
            throw new ReservationConflictException("Room is already booked for this time slot", conflicts);
        }

        // Create reservation
        Reservation reservation = new Reservation(userId, roomId, title, date, startTime, endTime);
        reservation.setNotes(notes);
        reservation = reservationDAO.create(reservation);

        // Get room name for notification
        Room room = roomDAO.findById(roomId);
        if (room != null) {
            reservation.setRoomName(room.getName());
        }

        // Send notification
        if (notificationServer != null) {
            notificationServer.broadcastRoomBooked(roomId, reservation.getRoomName(),
                    date.toString() + " " + startTime.toString().substring(0, 5) + " - " + endTime.toString().substring(0, 5));
        }

        return reservation;
    }

    /**
     * Update an existing reservation.
     */
    public synchronized Reservation updateReservation(int reservationId, int roomId, String title,
                                                       Date date, Time startTime, Time endTime, String notes)
            throws SQLException, ReservationConflictException {

        Reservation existing = reservationDAO.findById(reservationId);
        if (existing == null) {
            throw new IllegalArgumentException("Reservation not found");
        }

        // Validate times
        if (startTime.after(endTime) || startTime.equals(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        // Check for conflicts excluding current reservation
        if (reservationDAO.hasConflictExcluding(roomId, date, startTime, endTime, reservationId)) {
            List<Reservation> conflicts = reservationDAO.findByRoomAndDate(roomId, date);
            throw new ReservationConflictException("Room is already booked for this time slot", conflicts);
        }

        // Update reservation
        existing.setRoomId(roomId);
        existing.setTitle(title);
        existing.setReservationDate(date);
        existing.setStartTime(startTime);
        existing.setEndTime(endTime);
        existing.setNotes(notes);

        reservationDAO.update(existing);

        // Notify availability update
        if (notificationServer != null) {
            notificationServer.broadcastAvailabilityUpdate(roomId);
        }

        return reservationDAO.findById(reservationId);
    }

    /**
     * Cancel a reservation.
     */
    public boolean cancelReservation(int reservationId, int userId, boolean isAdmin) throws SQLException {
        Reservation reservation = reservationDAO.findById(reservationId);
        if (reservation == null) {
            return false;
        }

        // Only owner or admin can cancel
        if (!isAdmin && reservation.getUserId() != userId) {
            throw new SecurityException("You can only cancel your own reservations");
        }

        boolean cancelled = reservationDAO.cancel(reservationId);

        // Send notification
        if (cancelled && notificationServer != null) {
            Room room = roomDAO.findById(reservation.getRoomId());
            String roomName = room != null ? room.getName() : "Room " + reservation.getRoomId();
            notificationServer.broadcastRoomCancelled(reservation.getRoomId(), roomName,
                    reservation.getReservationDate().toString());
        }

        return cancelled;
    }

    /**
     * Get reservation by ID.
     */
    public Reservation getReservation(int reservationId) throws SQLException {
        return reservationDAO.findById(reservationId);
    }

    /**
     * Get all reservations for a user.
     */
    public List<Reservation> getUserReservations(int userId) throws SQLException {
        return reservationDAO.findByUserId(userId);
    }

    /**
     * Get all reservations (admin).
     */
    public List<Reservation> getAllReservations() throws SQLException {
        return reservationDAO.findAll();
    }

    /**
     * Get reservations for a room on a specific date.
     */
    public List<Reservation> getRoomReservations(int roomId, Date date) throws SQLException {
        return reservationDAO.findByRoomAndDate(roomId, date);
    }

    /**
     * Check if a room is available for a time slot.
     */
    public boolean checkAvailability(int roomId, Date date, Time startTime, Time endTime) throws SQLException {
        return !reservationDAO.hasConflict(roomId, date, startTime, endTime);
    }

    /**
     * Get available rooms for a time slot.
     */
    public List<Room> getAvailableRooms(Date date, Time startTime, Time endTime) throws SQLException {
        return roomDAO.findAvailableRooms(date, startTime, endTime);
    }

    /**
     * Get alternative time slots when a conflict occurs.
     */
    public List<String> getSuggestedTimeSlots(int roomId, Date date) throws SQLException {
        List<Reservation> reservations = reservationDAO.findByRoomAndDate(roomId, date);
        List<String> suggestions = new ArrayList<>();

        // Working hours: 8:00 - 18:00
        Time workStart = Time.valueOf("08:00:00");
        Time workEnd = Time.valueOf("18:00:00");

        if (reservations.isEmpty()) {
            suggestions.add("08:00 - 10:00");
            suggestions.add("10:00 - 12:00");
            suggestions.add("14:00 - 16:00");
            suggestions.add("16:00 - 18:00");
            return suggestions;
        }

        // Sort reservations by start time
        reservations.sort((a, b) -> a.getStartTime().compareTo(b.getStartTime()));

        // Find gaps between reservations
        Time currentTime = workStart;
        for (Reservation res : reservations) {
            if (res.getStartTime().after(currentTime)) {
                // There's a gap
                long gapMinutes = (res.getStartTime().getTime() - currentTime.getTime()) / 60000;
                if (gapMinutes >= 60) {
                    suggestions.add(currentTime.toString().substring(0, 5) + " - " +
                            res.getStartTime().toString().substring(0, 5));
                }
            }
            if (res.getEndTime().after(currentTime)) {
                currentTime = res.getEndTime();
            }
        }

        // Check if there's time after last reservation
        if (currentTime.before(workEnd)) {
            long gapMinutes = (workEnd.getTime() - currentTime.getTime()) / 60000;
            if (gapMinutes >= 60) {
                suggestions.add(currentTime.toString().substring(0, 5) + " - " +
                        workEnd.toString().substring(0, 5));
            }
        }

        return suggestions;
    }

    /**
     * Custom exception for reservation conflicts.
     */
    public static class ReservationConflictException extends Exception {
        private final List<Reservation> conflictingReservations;

        public ReservationConflictException(String message, List<Reservation> conflicts) {
            super(message);
            this.conflictingReservations = conflicts;
        }

        public List<Reservation> getConflictingReservations() {
            return conflictingReservations;
        }
    }
}
