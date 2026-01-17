package com.reservation.common.dto;

import java.io.Serializable;

/**
 * DTO for reservation requests.
 */
public class ReservationRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private int userId;
    private int roomId;
    private String title;
    private String reservationDate; // Format: yyyy-MM-dd
    private String startTime;       // Format: HH:mm
    private String endTime;         // Format: HH:mm
    private String notes;

    public ReservationRequest() {}

    public ReservationRequest(int userId, int roomId, String title, String reservationDate,
                              String startTime, String endTime) {
        this.userId = userId;
        this.roomId = roomId;
        this.title = title;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(String reservationDate) {
        this.reservationDate = reservationDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
