package com.reservation.server.dao;

import com.reservation.common.model.Reservation;
import com.reservation.common.model.ReservationStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Reservation operations.
 */
public class ReservationDAO {
    private final DatabaseConnection db;

    public ReservationDAO() {
        this.db = DatabaseConnection.getInstance();
    }

    /**
     * Create a new reservation.
     */
    public Reservation create(Reservation reservation) throws SQLException {
        String sql = "INSERT INTO reservations (user_id, room_id, title, reservation_date, start_time, end_time, status, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, reservation.getUserId());
            stmt.setInt(2, reservation.getRoomId());
            stmt.setString(3, reservation.getTitle());
            stmt.setDate(4, reservation.getReservationDate());
            stmt.setTime(5, reservation.getStartTime());
            stmt.setTime(6, reservation.getEndTime());
            stmt.setString(7, reservation.getStatus().name());
            stmt.setString(8, reservation.getNotes());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating reservation failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    reservation.setId(generatedKeys.getInt(1));
                }
            }
        }
        return reservation;
    }

    /**
     * Find reservation by ID.
     */
    public Reservation findById(int id) throws SQLException {
        String sql = "SELECT r.*, u.username as user_name, rm.name as room_name " +
                "FROM reservations r " +
                "JOIN users u ON r.user_id = u.id " +
                "JOIN rooms rm ON r.room_id = rm.id " +
                "WHERE r.id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToReservation(rs);
                }
            }
        }
        return null;
    }

    /**
     * Get all reservations for a user.
     */
    public List<Reservation> findByUserId(int userId) throws SQLException {
        String sql = "SELECT r.*, u.username as user_name, rm.name as room_name " +
                "FROM reservations r " +
                "JOIN users u ON r.user_id = u.id " +
                "JOIN rooms rm ON r.room_id = rm.id " +
                "WHERE r.user_id = ? " +
                "ORDER BY r.reservation_date DESC, r.start_time";

        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        }
        return reservations;
    }

    /**
     * Get reservations for a room on a specific date.
     */
    public List<Reservation> findByRoomAndDate(int roomId, Date date) throws SQLException {
        String sql = "SELECT r.*, u.username as user_name, rm.name as room_name " +
                "FROM reservations r " +
                "JOIN users u ON r.user_id = u.id " +
                "JOIN rooms rm ON r.room_id = rm.id " +
                "WHERE r.room_id = ? AND r.reservation_date = ? AND r.status = 'ACTIVE' " +
                "ORDER BY r.start_time";

        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, roomId);
            stmt.setDate(2, date);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        }
        return reservations;
    }

    /**
     * Get all reservations (for admin).
     */
    public List<Reservation> findAll() throws SQLException {
        String sql = "SELECT r.*, u.username as user_name, rm.name as room_name " +
                "FROM reservations r " +
                "JOIN users u ON r.user_id = u.id " +
                "JOIN rooms rm ON r.room_id = rm.id " +
                "ORDER BY r.reservation_date DESC, r.start_time";

        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        }
        return reservations;
    }

    /**
     * Get active reservations for a date range.
     */
    public List<Reservation> findByDateRange(Date startDate, Date endDate) throws SQLException {
        String sql = "SELECT r.*, u.username as user_name, rm.name as room_name " +
                "FROM reservations r " +
                "JOIN users u ON r.user_id = u.id " +
                "JOIN rooms rm ON r.room_id = rm.id " +
                "WHERE r.reservation_date BETWEEN ? AND ? AND r.status = 'ACTIVE' " +
                "ORDER BY r.reservation_date, r.start_time";

        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, startDate);
            stmt.setDate(2, endDate);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        }
        return reservations;
    }

    /**
     * Check if there's a conflict for a room at a given time slot.
     */
    public boolean hasConflict(int roomId, Date date, Time startTime, Time endTime) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations " +
                "WHERE room_id = ? AND reservation_date = ? AND status = 'ACTIVE' " +
                "AND ((start_time < ? AND end_time > ?) " +
                "OR (start_time < ? AND end_time > ?) " +
                "OR (start_time >= ? AND end_time <= ?))";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, roomId);
            stmt.setDate(2, date);
            stmt.setTime(3, endTime);
            stmt.setTime(4, startTime);
            stmt.setTime(5, startTime);
            stmt.setTime(6, startTime);
            stmt.setTime(7, startTime);
            stmt.setTime(8, endTime);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Check conflict excluding a specific reservation (for updates).
     */
    public boolean hasConflictExcluding(int roomId, Date date, Time startTime, Time endTime, int excludeReservationId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations " +
                "WHERE room_id = ? AND reservation_date = ? AND status = 'ACTIVE' AND id != ? " +
                "AND ((start_time < ? AND end_time > ?) " +
                "OR (start_time < ? AND end_time > ?) " +
                "OR (start_time >= ? AND end_time <= ?))";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, roomId);
            stmt.setDate(2, date);
            stmt.setInt(3, excludeReservationId);
            stmt.setTime(4, endTime);
            stmt.setTime(5, startTime);
            stmt.setTime(6, startTime);
            stmt.setTime(7, startTime);
            stmt.setTime(8, startTime);
            stmt.setTime(9, endTime);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Update reservation.
     */
    public boolean update(Reservation reservation) throws SQLException {
        String sql = "UPDATE reservations SET room_id = ?, title = ?, reservation_date = ?, " +
                "start_time = ?, end_time = ?, status = ?, notes = ? WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reservation.getRoomId());
            stmt.setString(2, reservation.getTitle());
            stmt.setDate(3, reservation.getReservationDate());
            stmt.setTime(4, reservation.getStartTime());
            stmt.setTime(5, reservation.getEndTime());
            stmt.setString(6, reservation.getStatus().name());
            stmt.setString(7, reservation.getNotes());
            stmt.setInt(8, reservation.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Cancel a reservation.
     */
    public boolean cancel(int reservationId) throws SQLException {
        String sql = "UPDATE reservations SET status = 'CANCELLED' WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reservationId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Delete reservation permanently.
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM reservations WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Get reservation count for statistics.
     */
    public int getReservationCount(Date startDate, Date endDate) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservations WHERE reservation_date BETWEEN ? AND ?";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, startDate);
            stmt.setDate(2, endDate);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    /**
     * Map ResultSet to Reservation object.
     */
    private Reservation mapResultSetToReservation(ResultSet rs) throws SQLException {
        Reservation reservation = new Reservation();
        reservation.setId(rs.getInt("id"));
        reservation.setUserId(rs.getInt("user_id"));
        reservation.setRoomId(rs.getInt("room_id"));
        reservation.setTitle(rs.getString("title"));
        reservation.setReservationDate(rs.getDate("reservation_date"));
        reservation.setStartTime(rs.getTime("start_time"));
        reservation.setEndTime(rs.getTime("end_time"));
        reservation.setStatus(ReservationStatus.valueOf(rs.getString("status")));
        reservation.setNotes(rs.getString("notes"));
        reservation.setCreatedAt(rs.getTimestamp("created_at"));
        reservation.setUpdatedAt(rs.getTimestamp("updated_at"));

        // Optional joined fields
        try {
            reservation.setUserName(rs.getString("user_name"));
            reservation.setRoomName(rs.getString("room_name"));
        } catch (SQLException e) {
            // These fields may not be present in all queries
        }

        return reservation;
    }
}
