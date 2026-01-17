package com.reservation.server.rest;

import com.reservation.common.dto.ApiResponse;
import com.reservation.common.model.Room;
import com.reservation.common.model.RoomType;
import com.reservation.common.model.User;
import com.reservation.server.dao.RoomDAO;
import com.reservation.server.dao.UserDAO;
import com.reservation.server.service.ReservationService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;

/**
 * JAX-RS REST Resource for room operations.
 * Provides lightweight API for room queries and availability checking.
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {
    private final RoomDAO roomDAO;
    private final UserDAO userDAO;
    private final ReservationService reservationService;

    public RoomResource() {
        this.roomDAO = new RoomDAO();
        this.userDAO = new UserDAO();
        this.reservationService = new ReservationService();
    }

    /**
     * Get all rooms.
     * GET /api/rooms
     */
    @GET
    public Response getAllRooms() {
        try {
            List<Room> rooms = roomDAO.findAll();
            return Response.ok(ApiResponse.success(rooms)).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Get room by ID.
     * GET /api/rooms/{id}
     */
    @GET
    @Path("/{id}")
    public Response getRoomById(@PathParam("id") int id) {
        try {
            Room room = roomDAO.findById(id);
            if (room != null) {
                return Response.ok(ApiResponse.success(room)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Room not found"))
                        .build();
            }
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Get rooms by type.
     * GET /api/rooms/type/{type}
     */
    @GET
    @Path("/type/{type}")
    public Response getRoomsByType(@PathParam("type") String type) {
        try {
            RoomType roomType = RoomType.valueOf(type.toUpperCase());
            List<Room> rooms = roomDAO.findByType(roomType);
            return Response.ok(ApiResponse.success(rooms)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Invalid room type. Use: SMALL, MEDIUM, or LARGE"))
                    .build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Check room availability.
     * GET /api/rooms/{id}/availability?date=2025-01-20&startTime=09:00&endTime=10:00
     */
    @GET
    @Path("/{id}/availability")
    public Response checkAvailability(
            @PathParam("id") int roomId,
            @QueryParam("date") String dateStr,
            @QueryParam("startTime") String startTimeStr,
            @QueryParam("endTime") String endTimeStr) {

        try {
            // Validate parameters
            if (dateStr == null || startTimeStr == null || endTimeStr == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("Missing required parameters: date, startTime, endTime"))
                        .build();
            }

            Date date = Date.valueOf(dateStr);
            Time startTime = Time.valueOf(startTimeStr + ":00");
            Time endTime = Time.valueOf(endTimeStr + ":00");

            boolean isAvailable = reservationService.checkAvailability(roomId, date, startTime, endTime);

            AvailabilityResponse response = new AvailabilityResponse();
            response.setRoomId(roomId);
            response.setDate(dateStr);
            response.setStartTime(startTimeStr);
            response.setEndTime(endTimeStr);
            response.setAvailable(isAvailable);

            if (!isAvailable) {
                // Get suggested time slots
                response.setSuggestedTimeSlots(reservationService.getSuggestedTimeSlots(roomId, date));
            }

            return Response.ok(ApiResponse.success(response)).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Invalid date/time format. Use date=yyyy-MM-dd, time=HH:mm"))
                    .build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Get available rooms for a time slot.
     * GET /api/rooms/available?date=2025-01-20&startTime=09:00&endTime=10:00
     */
    @GET
    @Path("/available")
    public Response getAvailableRooms(
            @QueryParam("date") String dateStr,
            @QueryParam("startTime") String startTimeStr,
            @QueryParam("endTime") String endTimeStr) {

        try {
            if (dateStr == null || startTimeStr == null || endTimeStr == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("Missing required parameters: date, startTime, endTime"))
                        .build();
            }

            Date date = Date.valueOf(dateStr);
            Time startTime = Time.valueOf(startTimeStr + ":00");
            Time endTime = Time.valueOf(endTimeStr + ":00");

            List<Room> availableRooms = reservationService.getAvailableRooms(date, startTime, endTime);
            return Response.ok(ApiResponse.success("Found " + availableRooms.size() + " available rooms", availableRooms)).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Invalid date/time format"))
                    .build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Get rooms with minimum capacity.
     * GET /api/rooms/capacity/{minCapacity}
     */
    @GET
    @Path("/capacity/{minCapacity}")
    public Response getRoomsByCapacity(@PathParam("minCapacity") int minCapacity) {
        try {
            List<Room> rooms = roomDAO.findByMinCapacity(minCapacity);
            return Response.ok(ApiResponse.success(rooms)).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Create a new room (admin only).
     * POST /api/rooms
     */
    @POST
    public Response createRoom(RoomRequest request, @QueryParam("adminUserId") int adminUserId) {
        try {
            // Verify admin access
            User admin = userDAO.findById(adminUserId);
            if (admin == null || !admin.isAdmin()) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(ApiResponse.error("Admin access required"))
                        .build();
            }

            // Validate request
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("Room name is required"))
                        .build();
            }

            // Create room
            Room room = new Room();
            room.setName(request.getName());
            room.setRoomType(RoomType.valueOf(request.getRoomType().toUpperCase()));
            room.setCapacity(request.getCapacity());
            room.setHasWhiteboard(request.isHasWhiteboard());
            room.setHasProjector(request.isHasProjector());
            room.setHasVideoConference(request.isHasVideoConference());
            room.setHasMicrophone(request.isHasMicrophone());
            room.setHasPresentationScreen(request.isHasPresentationScreen());
            room.setDescription(request.getDescription());
            room.setActive(true);

            Room created = roomDAO.create(room);
            return Response.status(Response.Status.CREATED)
                    .entity(ApiResponse.success("Room created successfully", created))
                    .build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Invalid room type. Use: SMALL, MEDIUM, or LARGE"))
                    .build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Update a room (admin only).
     * PUT /api/rooms/{id}
     */
    @PUT
    @Path("/{id}")
    public Response updateRoom(
            @PathParam("id") int roomId,
            RoomRequest request,
            @QueryParam("adminUserId") int adminUserId) {

        try {
            // Verify admin access
            User admin = userDAO.findById(adminUserId);
            if (admin == null || !admin.isAdmin()) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(ApiResponse.error("Admin access required"))
                        .build();
            }

            // Check if room exists
            Room existing = roomDAO.findById(roomId);
            if (existing == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Room not found"))
                        .build();
            }

            // Update room fields
            existing.setName(request.getName() != null ? request.getName() : existing.getName());
            if (request.getRoomType() != null) {
                existing.setRoomType(RoomType.valueOf(request.getRoomType().toUpperCase()));
            }
            if (request.getCapacity() > 0) {
                existing.setCapacity(request.getCapacity());
            }
            existing.setHasWhiteboard(request.isHasWhiteboard());
            existing.setHasProjector(request.isHasProjector());
            existing.setHasVideoConference(request.isHasVideoConference());
            existing.setHasMicrophone(request.isHasMicrophone());
            existing.setHasPresentationScreen(request.isHasPresentationScreen());
            if (request.getDescription() != null) {
                existing.setDescription(request.getDescription());
            }

            boolean updated = roomDAO.update(existing);
            if (updated) {
                return Response.ok(ApiResponse.success("Room updated successfully", existing)).build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(ApiResponse.error("Failed to update room"))
                        .build();
            }

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Invalid room type. Use: SMALL, MEDIUM, or LARGE"))
                    .build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Delete a room (admin only - soft delete).
     * DELETE /api/rooms/{id}
     */
    @DELETE
    @Path("/{id}")
    public Response deleteRoom(
            @PathParam("id") int roomId,
            @QueryParam("adminUserId") int adminUserId) {

        try {
            // Verify admin access
            User admin = userDAO.findById(adminUserId);
            if (admin == null || !admin.isAdmin()) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(ApiResponse.error("Admin access required"))
                        .build();
            }

            // Check if room exists
            Room existing = roomDAO.findById(roomId);
            if (existing == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Room not found"))
                        .build();
            }

            boolean deleted = roomDAO.delete(roomId);
            if (deleted) {
                return Response.ok(ApiResponse.success("Room deleted successfully", null)).build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(ApiResponse.error("Failed to delete room"))
                        .build();
            }

        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    // Inner class for room request
    public static class RoomRequest {
        private String name;
        private String roomType;
        private int capacity;
        private boolean hasWhiteboard;
        private boolean hasProjector;
        private boolean hasVideoConference;
        private boolean hasMicrophone;
        private boolean hasPresentationScreen;
        private String description;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getRoomType() { return roomType; }
        public void setRoomType(String roomType) { this.roomType = roomType; }
        public int getCapacity() { return capacity; }
        public void setCapacity(int capacity) { this.capacity = capacity; }
        public boolean isHasWhiteboard() { return hasWhiteboard; }
        public void setHasWhiteboard(boolean hasWhiteboard) { this.hasWhiteboard = hasWhiteboard; }
        public boolean isHasProjector() { return hasProjector; }
        public void setHasProjector(boolean hasProjector) { this.hasProjector = hasProjector; }
        public boolean isHasVideoConference() { return hasVideoConference; }
        public void setHasVideoConference(boolean hasVideoConference) { this.hasVideoConference = hasVideoConference; }
        public boolean isHasMicrophone() { return hasMicrophone; }
        public void setHasMicrophone(boolean hasMicrophone) { this.hasMicrophone = hasMicrophone; }
        public boolean isHasPresentationScreen() { return hasPresentationScreen; }
        public void setHasPresentationScreen(boolean hasPresentationScreen) { this.hasPresentationScreen = hasPresentationScreen; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    // Inner class for availability response
    public static class AvailabilityResponse {
        private int roomId;
        private String date;
        private String startTime;
        private String endTime;
        private boolean available;
        private List<String> suggestedTimeSlots;

        public int getRoomId() { return roomId; }
        public void setRoomId(int roomId) { this.roomId = roomId; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getStartTime() { return startTime; }
        public void setStartTime(String startTime) { this.startTime = startTime; }
        public String getEndTime() { return endTime; }
        public void setEndTime(String endTime) { this.endTime = endTime; }
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
        public List<String> getSuggestedTimeSlots() { return suggestedTimeSlots; }
        public void setSuggestedTimeSlots(List<String> suggestedTimeSlots) { this.suggestedTimeSlots = suggestedTimeSlots; }
    }
}
