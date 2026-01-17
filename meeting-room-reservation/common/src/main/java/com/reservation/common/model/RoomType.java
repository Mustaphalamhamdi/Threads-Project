package com.reservation.common.model;

import java.io.Serializable;

/**
 * Enum representing the types of meeting rooms.
 * As per project specifications:
 * - SMALL: 4-6 persons, whiteboard + projector
 * - MEDIUM: 6-12 persons, whiteboard + projector + video conference
 * - LARGE: 12-25 persons, all equipment including microphones and presentation screen
 */
public enum RoomType implements Serializable {
    SMALL("Petite salle", 4, 6),
    MEDIUM("Salle moyenne", 6, 12),
    LARGE("Grande salle", 12, 25);

    private final String description;
    private final int minCapacity;
    private final int maxCapacity;

    RoomType(String description, int minCapacity, int maxCapacity) {
        this.description = description;
        this.minCapacity = minCapacity;
        this.maxCapacity = maxCapacity;
    }

    public String getDescription() {
        return description;
    }

    public int getMinCapacity() {
        return minCapacity;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }
}
