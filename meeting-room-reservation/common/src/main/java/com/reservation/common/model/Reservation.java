package com.reservation.common.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Reservation entity representing a room booking.
 */
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private int roomId;
    private String title;
    private Date reservationDate;
    private Time startTime;
    private Time endTime;
    private ReservationStatus status;
    private String notes;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Additional fields for display purposes (populated by joins)
    private String userName;
    private String roomName;

    public Reservation() {
        this.status = ReservationStatus.ACTIVE;
    }

    public Reservation(int userId, int roomId, String title, Date reservationDate, Time startTime, Time endTime) {
        this();
        this.userId = userId;
        this.roomId = roomId;
        this.title = title;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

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

    public Date getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(Date reservationDate) {
        this.reservationDate = reservationDate;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public boolean isActive() {
        return status == ReservationStatus.ACTIVE;
    }

    /**
     * Get formatted time slot string.
     */
    public String getTimeSlot() {
        return startTime.toString().substring(0, 5) + " - " + endTime.toString().substring(0, 5);
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", roomName='" + roomName + '\'' +
                ", date=" + reservationDate +
                ", time=" + getTimeSlot() +
                ", status=" + status +
                '}';
    }
}
