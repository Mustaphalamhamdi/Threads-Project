package com.reservation.common.model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Room entity representing a meeting room.
 * Equipment varies by room type:
 * - SMALL: whiteboard + projector
 * - MEDIUM: whiteboard + projector + video conference
 * - LARGE: all above + microphones + presentation screen
 */
public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private RoomType roomType;
    private int capacity;
    private boolean hasWhiteboard;
    private boolean hasProjector;
    private boolean hasVideoConference;
    private boolean hasMicrophone;
    private boolean hasPresentationScreen;
    private String description;
    private boolean isActive;
    private Timestamp createdAt;

    public Room() {
        this.isActive = true;
        this.hasWhiteboard = true;
        this.hasProjector = true;
    }

    public Room(String name, RoomType roomType, int capacity) {
        this();
        this.name = name;
        this.roomType = roomType;
        this.capacity = capacity;
        applyDefaultEquipment();
    }

    /**
     * Apply default equipment based on room type.
     */
    private void applyDefaultEquipment() {
        switch (roomType) {
            case SMALL:
                this.hasWhiteboard = true;
                this.hasProjector = true;
                this.hasVideoConference = false;
                this.hasMicrophone = false;
                this.hasPresentationScreen = false;
                break;
            case MEDIUM:
                this.hasWhiteboard = true;
                this.hasProjector = true;
                this.hasVideoConference = true;
                this.hasMicrophone = false;
                this.hasPresentationScreen = false;
                break;
            case LARGE:
                this.hasWhiteboard = true;
                this.hasProjector = true;
                this.hasVideoConference = true;
                this.hasMicrophone = true;
                this.hasPresentationScreen = true;
                break;
        }
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public boolean isHasWhiteboard() {
        return hasWhiteboard;
    }

    public void setHasWhiteboard(boolean hasWhiteboard) {
        this.hasWhiteboard = hasWhiteboard;
    }

    public boolean isHasProjector() {
        return hasProjector;
    }

    public void setHasProjector(boolean hasProjector) {
        this.hasProjector = hasProjector;
    }

    public boolean isHasVideoConference() {
        return hasVideoConference;
    }

    public void setHasVideoConference(boolean hasVideoConference) {
        this.hasVideoConference = hasVideoConference;
    }

    public boolean isHasMicrophone() {
        return hasMicrophone;
    }

    public void setHasMicrophone(boolean hasMicrophone) {
        this.hasMicrophone = hasMicrophone;
    }

    public boolean isHasPresentationScreen() {
        return hasPresentationScreen;
    }

    public void setHasPresentationScreen(boolean hasPresentationScreen) {
        this.hasPresentationScreen = hasPresentationScreen;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Get a formatted string of all equipment available in this room.
     */
    public String getEquipmentList() {
        StringBuilder sb = new StringBuilder();
        if (hasWhiteboard) sb.append("Tableau blanc, ");
        if (hasProjector) sb.append("Projecteur, ");
        if (hasVideoConference) sb.append("Videoconference, ");
        if (hasMicrophone) sb.append("Microphones, ");
        if (hasPresentationScreen) sb.append("Ecran de presentation, ");

        String result = sb.toString();
        if (result.endsWith(", ")) {
            result = result.substring(0, result.length() - 2);
        }
        return result;
    }

    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", roomType=" + roomType +
                ", capacity=" + capacity +
                ", equipment='" + getEquipmentList() + '\'' +
                '}';
    }
}
