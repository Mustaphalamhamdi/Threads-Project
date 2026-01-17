package com.reservation.server.dao;

import com.reservation.common.model.Room;
import com.reservation.common.model.RoomType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Room operations.
 */
public class RoomDAO {
    private final DatabaseConnection db;

    public RoomDAO() {
        this.db = DatabaseConnection.getInstance();
    }

    /**
     * Create a new room.
     */
    public Room create(Room room) throws SQLException {
        String sql = "INSERT INTO rooms (name, room_type, capacity, has_whiteboard, has_projector, " +
                "has_video_conference, has_microphone, has_presentation_screen, description, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, room.getName());
            stmt.setString(2, room.getRoomType().name());
            stmt.setInt(3, room.getCapacity());
            stmt.setBoolean(4, room.isHasWhiteboard());
            stmt.setBoolean(5, room.isHasProjector());
            stmt.setBoolean(6, room.isHasVideoConference());
            stmt.setBoolean(7, room.isHasMicrophone());
            stmt.setBoolean(8, room.isHasPresentationScreen());
            stmt.setString(9, room.getDescription());
            stmt.setBoolean(10, room.isActive());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating room failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    room.setId(generatedKeys.getInt(1));
                }
            }
        }
        return room;
    }

    /**
     * Find room by ID.
     */
    public Room findById(int id) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoom(rs);
                }
            }
        }
        return null;
    }

    /**
     * Get all active rooms.
     */
    public List<Room> findAll() throws SQLException {
        String sql = "SELECT * FROM rooms WHERE is_active = TRUE ORDER BY name";
        List<Room> rooms = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }
        }
        return rooms;
    }

    /**
     * Get rooms by type.
     */
    public List<Room> findByType(RoomType roomType) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE room_type = ? AND is_active = TRUE ORDER BY name";
        List<Room> rooms = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, roomType.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapResultSetToRoom(rs));
                }
            }
        }
        return rooms;
    }

    /**
     * Get rooms with minimum capacity.
     */
    public List<Room> findByMinCapacity(int minCapacity) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE capacity >= ? AND is_active = TRUE ORDER BY capacity";
        List<Room> rooms = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, minCapacity);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapResultSetToRoom(rs));
                }
            }
        }
        return rooms;
    }

    /**
     * Get available rooms for a given time slot (no conflicting reservations).
     */
    public List<Room> findAvailableRooms(Date date, Time startTime, Time endTime) throws SQLException {
        String sql = "SELECT r.* FROM rooms r WHERE r.is_active = TRUE AND r.id NOT IN (" +
                "SELECT DISTINCT res.room_id FROM reservations res " +
                "WHERE res.reservation_date = ? AND res.status = 'ACTIVE' " +
                "AND ((res.start_time < ? AND res.end_time > ?) " +
                "OR (res.start_time < ? AND res.end_time > ?) " +
                "OR (res.start_time >= ? AND res.end_time <= ?))) " +
                "ORDER BY r.name";

        List<Room> rooms = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, date);
            stmt.setTime(2, endTime);
            stmt.setTime(3, startTime);
            stmt.setTime(4, startTime);
            stmt.setTime(5, startTime);
            stmt.setTime(6, startTime);
            stmt.setTime(7, endTime);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapResultSetToRoom(rs));
                }
            }
        }
        return rooms;
    }

    /**
     * Update room information.
     */
    public boolean update(Room room) throws SQLException {
        String sql = "UPDATE rooms SET name = ?, room_type = ?, capacity = ?, has_whiteboard = ?, " +
                "has_projector = ?, has_video_conference = ?, has_microphone = ?, " +
                "has_presentation_screen = ?, description = ?, is_active = ? WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, room.getName());
            stmt.setString(2, room.getRoomType().name());
            stmt.setInt(3, room.getCapacity());
            stmt.setBoolean(4, room.isHasWhiteboard());
            stmt.setBoolean(5, room.isHasProjector());
            stmt.setBoolean(6, room.isHasVideoConference());
            stmt.setBoolean(7, room.isHasMicrophone());
            stmt.setBoolean(8, room.isHasPresentationScreen());
            stmt.setString(9, room.getDescription());
            stmt.setBoolean(10, room.isActive());
            stmt.setInt(11, room.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Soft delete room (set is_active = false).
     */
    public boolean delete(int id) throws SQLException {
        String sql = "UPDATE rooms SET is_active = FALSE WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Map ResultSet to Room object.
     */
    private Room mapResultSetToRoom(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setId(rs.getInt("id"));
        room.setName(rs.getString("name"));
        room.setRoomType(RoomType.valueOf(rs.getString("room_type")));
        room.setCapacity(rs.getInt("capacity"));
        room.setHasWhiteboard(rs.getBoolean("has_whiteboard"));
        room.setHasProjector(rs.getBoolean("has_projector"));
        room.setHasVideoConference(rs.getBoolean("has_video_conference"));
        room.setHasMicrophone(rs.getBoolean("has_microphone"));
        room.setHasPresentationScreen(rs.getBoolean("has_presentation_screen"));
        room.setDescription(rs.getString("description"));
        room.setActive(rs.getBoolean("is_active"));
        room.setCreatedAt(rs.getTimestamp("created_at"));
        return room;
    }
}
