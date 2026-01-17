package com.reservation.common.dto;

import java.io.Serializable;

/**
 * DTO for real-time notifications sent via TCP Socket.
 */
public class NotificationMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum NotificationType {
        ROOM_BOOKED,
        ROOM_CANCELLED,
        AVAILABILITY_UPDATE,
        SYSTEM_MESSAGE
    }

    private NotificationType type;
    private int roomId;
    private int reservationId;
    private String roomName;
    private String message;
    private String timestamp;

    public NotificationMessage() {}

    public NotificationMessage(NotificationType type, String message) {
        this.type = type;
        this.message = message;
        this.timestamp = java.time.LocalDateTime.now().toString();
    }

    public NotificationMessage(NotificationType type, int roomId, String roomName, String message) {
        this.type = type;
        this.roomId = roomId;
        this.roomName = roomName;
        this.message = message;
        this.timestamp = java.time.LocalDateTime.now().toString();
    }

    // Getters and Setters
    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Convert to JSON string for socket transmission.
     */
    public String toJson() {
        return String.format("{\"type\":\"%s\",\"roomId\":%d,\"reservationId\":%d,\"roomName\":\"%s\",\"message\":\"%s\",\"timestamp\":\"%s\"}",
                type, roomId, reservationId, roomName != null ? roomName : "", message != null ? message : "", timestamp);
    }

    /**
     * Parse from JSON string.
     */
    public static NotificationMessage fromJson(String json) {
        NotificationMessage msg = new NotificationMessage();
        // Simple JSON parsing
        if (json.contains("\"type\":\"ROOM_BOOKED\"")) {
            msg.setType(NotificationType.ROOM_BOOKED);
        } else if (json.contains("\"type\":\"ROOM_CANCELLED\"")) {
            msg.setType(NotificationType.ROOM_CANCELLED);
        } else if (json.contains("\"type\":\"AVAILABILITY_UPDATE\"")) {
            msg.setType(NotificationType.AVAILABILITY_UPDATE);
        } else {
            msg.setType(NotificationType.SYSTEM_MESSAGE);
        }

        // Extract message
        int msgStart = json.indexOf("\"message\":\"") + 11;
        int msgEnd = json.indexOf("\"", msgStart);
        if (msgStart > 10 && msgEnd > msgStart) {
            msg.setMessage(json.substring(msgStart, msgEnd));
        }

        // Extract roomName
        int roomStart = json.indexOf("\"roomName\":\"") + 12;
        int roomEnd = json.indexOf("\"", roomStart);
        if (roomStart > 11 && roomEnd > roomStart) {
            msg.setRoomName(json.substring(roomStart, roomEnd));
        }

        return msg;
    }
}
