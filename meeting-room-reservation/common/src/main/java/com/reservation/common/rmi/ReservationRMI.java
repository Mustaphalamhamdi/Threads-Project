package com.reservation.common.rmi;

import com.reservation.common.model.Reservation;
import com.reservation.common.model.Room;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

/**
 * RMI interface for reservation operations.
 * Allows remote clients to perform reservations and check availability.
 */
public interface ReservationRMI extends Remote {

    /**
     * Make a new reservation.
     * @param userId User making the reservation
     * @param roomId Room to reserve
     * @param title Title of the meeting
     * @param date Date of reservation
     * @param startTime Start time
     * @param endTime End time
     * @return The created reservation, or null if conflict exists
     * @throws RemoteException If remote communication fails
     */
    Reservation makeReservation(int userId, int roomId, String title,
                                 Date date, Time startTime, Time endTime) throws RemoteException;

    /**
     * Check if a room is available for a given time slot.
     * @param roomId Room to check
     * @param date Date to check
     * @param startTime Start time
     * @param endTime End time
     * @return true if available, false if there's a conflict
     * @throws RemoteException If remote communication fails
     */
    boolean checkAvailability(int roomId, Date date, Time startTime, Time endTime) throws RemoteException;

    /**
     * Get all reservations for a specific user.
     * @param userId User ID
     * @return List of user's reservations
     * @throws RemoteException If remote communication fails
     */
    List<Reservation> getUserReservations(int userId) throws RemoteException;

    /**
     * Get all available rooms for a given time slot.
     * @param date Date to check
     * @param startTime Start time
     * @param endTime End time
     * @return List of available rooms
     * @throws RemoteException If remote communication fails
     */
    List<Room> getAvailableRooms(Date date, Time startTime, Time endTime) throws RemoteException;

    /**
     * Cancel a reservation.
     * @param reservationId Reservation ID to cancel
     * @param userId User requesting cancellation (must own the reservation or be admin)
     * @return true if cancelled successfully
     * @throws RemoteException If remote communication fails
     */
    boolean cancelReservation(int reservationId, int userId) throws RemoteException;
}
