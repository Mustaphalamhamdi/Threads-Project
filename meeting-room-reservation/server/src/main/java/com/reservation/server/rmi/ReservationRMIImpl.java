package com.reservation.server.rmi;

import com.reservation.common.model.Reservation;
import com.reservation.common.model.Room;
import com.reservation.common.rmi.ReservationRMI;
import com.reservation.server.dao.UserDAO;
import com.reservation.server.service.ReservationService;
import com.reservation.server.socket.NotificationServer;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

/**
 * RMI implementation for reservation operations.
 * Allows remote clients to perform reservations via RMI.
 */
public class ReservationRMIImpl extends UnicastRemoteObject implements ReservationRMI {
    private final ReservationService reservationService;
    private final UserDAO userDAO;

    public ReservationRMIImpl() throws RemoteException {
        super();
        this.reservationService = new ReservationService();
        this.userDAO = new UserDAO();
    }

    public ReservationRMIImpl(NotificationServer notificationServer) throws RemoteException {
        super();
        this.reservationService = new ReservationService();
        this.reservationService.setNotificationServer(notificationServer);
        this.userDAO = new UserDAO();
    }

    @Override
    public Reservation makeReservation(int userId, int roomId, String title,
                                        Date date, Time startTime, Time endTime) throws RemoteException {
        try {
            System.out.println("[RMI] makeReservation called - User: " + userId + ", Room: " + roomId);

            Reservation reservation = reservationService.createReservation(
                    userId, roomId, title, date, startTime, endTime, null);

            System.out.println("[RMI] Reservation created successfully - ID: " + reservation.getId());
            return reservation;

        } catch (ReservationService.ReservationConflictException e) {
            System.out.println("[RMI] Reservation conflict: " + e.getMessage());
            throw new RemoteException("Conflict: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("[RMI] Database error: " + e.getMessage());
            throw new RemoteException("Database error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("[RMI] Invalid input: " + e.getMessage());
            throw new RemoteException("Invalid input: " + e.getMessage());
        }
    }

    @Override
    public boolean checkAvailability(int roomId, Date date, Time startTime, Time endTime) throws RemoteException {
        try {
            System.out.println("[RMI] checkAvailability called - Room: " + roomId + ", Date: " + date);

            boolean available = reservationService.checkAvailability(roomId, date, startTime, endTime);

            System.out.println("[RMI] Room " + roomId + " availability: " + available);
            return available;

        } catch (SQLException e) {
            System.out.println("[RMI] Database error: " + e.getMessage());
            throw new RemoteException("Database error: " + e.getMessage());
        }
    }

    @Override
    public List<Reservation> getUserReservations(int userId) throws RemoteException {
        try {
            System.out.println("[RMI] getUserReservations called - User: " + userId);

            List<Reservation> reservations = reservationService.getUserReservations(userId);

            System.out.println("[RMI] Found " + reservations.size() + " reservations for user " + userId);
            return reservations;

        } catch (SQLException e) {
            System.out.println("[RMI] Database error: " + e.getMessage());
            throw new RemoteException("Database error: " + e.getMessage());
        }
    }

    @Override
    public List<Room> getAvailableRooms(Date date, Time startTime, Time endTime) throws RemoteException {
        try {
            System.out.println("[RMI] getAvailableRooms called - Date: " + date);

            List<Room> rooms = reservationService.getAvailableRooms(date, startTime, endTime);

            System.out.println("[RMI] Found " + rooms.size() + " available rooms");
            return rooms;

        } catch (SQLException e) {
            System.out.println("[RMI] Database error: " + e.getMessage());
            throw new RemoteException("Database error: " + e.getMessage());
        }
    }

    @Override
    public boolean cancelReservation(int reservationId, int userId) throws RemoteException {
        try {
            System.out.println("[RMI] cancelReservation called - Reservation: " + reservationId + ", User: " + userId);

            // Check if user is admin
            boolean isAdmin = false;
            try {
                var user = userDAO.findById(userId);
                isAdmin = user != null && user.isAdmin();
            } catch (SQLException e) {
                // Ignore, proceed as non-admin
            }

            boolean cancelled = reservationService.cancelReservation(reservationId, userId, isAdmin);

            System.out.println("[RMI] Reservation " + reservationId + " cancelled: " + cancelled);
            return cancelled;

        } catch (SecurityException e) {
            System.out.println("[RMI] Security error: " + e.getMessage());
            throw new RemoteException("Permission denied: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("[RMI] Database error: " + e.getMessage());
            throw new RemoteException("Database error: " + e.getMessage());
        }
    }
}
