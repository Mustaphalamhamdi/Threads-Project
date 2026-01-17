package com.reservation.server.rest;

import com.reservation.common.dto.ApiResponse;
import com.reservation.common.dto.ReservationRequest;
import com.reservation.common.model.Reservation;
import com.reservation.common.model.User;
import com.reservation.server.dao.UserDAO;
import com.reservation.server.service.ReservationService;
import com.reservation.server.socket.NotificationServer;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;

/**
 * JAX-RS REST Resource for reservation operations.
 * Provides API for modifying and cancelling reservations.
 */
@Path("/reservations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReservationResource {
    private final ReservationService reservationService;
    private final UserDAO userDAO;
    private static NotificationServer notificationServer;

    public ReservationResource() {
        this.reservationService = new ReservationService();
        this.userDAO = new UserDAO();
        if (notificationServer != null) {
            this.reservationService.setNotificationServer(notificationServer);
        }
    }

    public static void setNotificationServer(NotificationServer server) {
        notificationServer = server;
    }

    /**
     * Create a new reservation.
     * POST /api/reservations
     */
    @POST
    public Response createReservation(ReservationRequest request) {
        try {
            // Validate request
            if (request.getUserId() <= 0 || request.getRoomId() <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("userId and roomId are required"))
                        .build();
            }

            // Parse date and time
            Date date = Date.valueOf(request.getReservationDate());
            Time startTime = Time.valueOf(request.getStartTime() + ":00");
            Time endTime = Time.valueOf(request.getEndTime() + ":00");

            // Create reservation
            Reservation reservation = reservationService.createReservation(
                    request.getUserId(),
                    request.getRoomId(),
                    request.getTitle(),
                    date,
                    startTime,
                    endTime,
                    request.getNotes()
            );

            return Response.status(Response.Status.CREATED)
                    .entity(ApiResponse.success("Reservation created successfully", reservation))
                    .build();

        } catch (ReservationService.ReservationConflictException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(ApiResponse.error("Conflict: " + e.getMessage()))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Invalid input: " + e.getMessage()))
                    .build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Get user's reservations or all reservations (for admin).
     * GET /api/reservations?userId=1
     * GET /api/reservations/all?adminUserId=1 (for admin to get all reservations)
     */
    @GET
    public Response getUserReservations(@QueryParam("userId") int userId) {
        try {
            if (userId <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("userId parameter is required"))
                        .build();
            }

            List<Reservation> reservations = reservationService.getUserReservations(userId);
            return Response.ok(ApiResponse.success(reservations)).build();

        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Get all reservations (admin only).
     * GET /api/reservations/all?adminUserId=1
     */
    @GET
    @Path("/all")
    public Response getAllReservations(@QueryParam("adminUserId") int adminUserId) {
        try {
            if (adminUserId <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("adminUserId parameter is required"))
                        .build();
            }

            User admin = userDAO.findById(adminUserId);
            if (admin == null || !admin.isAdmin()) {
                return Response.status(Response.Status.FORBIDDEN)
                        .entity(ApiResponse.error("Admin access required"))
                        .build();
            }

            List<Reservation> reservations = reservationService.getAllReservations();
            return Response.ok(ApiResponse.success(reservations)).build();

        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Get reservation by ID.
     * GET /api/reservations/{id}
     */
    @GET
    @Path("/{id}")
    public Response getReservationById(@PathParam("id") int id) {
        try {
            Reservation reservation = reservationService.getReservation(id);
            if (reservation != null) {
                return Response.ok(ApiResponse.success(reservation)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Reservation not found"))
                        .build();
            }
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Get reservations for a room on a date.
     * GET /api/reservations/room/{roomId}?date=2025-01-20
     */
    @GET
    @Path("/room/{roomId}")
    public Response getRoomReservations(
            @PathParam("roomId") int roomId,
            @QueryParam("date") String dateStr) {

        try {
            if (dateStr == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("date parameter is required"))
                        .build();
            }

            Date date = Date.valueOf(dateStr);
            List<Reservation> reservations = reservationService.getRoomReservations(roomId, date);
            return Response.ok(ApiResponse.success(reservations)).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Invalid date format. Use yyyy-MM-dd"))
                    .build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Modify a reservation.
     * PUT /api/reservations/{id}
     */
    @PUT
    @Path("/{id}")
    public Response updateReservation(
            @PathParam("id") int reservationId,
            ReservationRequest request) {

        try {
            // Validate ownership
            Reservation existing = reservationService.getReservation(reservationId);
            if (existing == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Reservation not found"))
                        .build();
            }

            if (existing.getUserId() != request.getUserId()) {
                User user = userDAO.findById(request.getUserId());
                if (user == null || !user.isAdmin()) {
                    return Response.status(Response.Status.FORBIDDEN)
                            .entity(ApiResponse.error("You can only modify your own reservations"))
                            .build();
                }
            }

            // Parse date and time
            Date date = Date.valueOf(request.getReservationDate());
            Time startTime = Time.valueOf(request.getStartTime() + ":00");
            Time endTime = Time.valueOf(request.getEndTime() + ":00");

            // Update reservation
            Reservation updated = reservationService.updateReservation(
                    reservationId,
                    request.getRoomId(),
                    request.getTitle(),
                    date,
                    startTime,
                    endTime,
                    request.getNotes()
            );

            return Response.ok(ApiResponse.success("Reservation updated successfully", updated)).build();

        } catch (ReservationService.ReservationConflictException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(ApiResponse.error("Conflict: " + e.getMessage()))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error("Invalid input: " + e.getMessage()))
                    .build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Cancel a reservation.
     * DELETE /api/reservations/{id}?userId=1
     */
    @DELETE
    @Path("/{id}")
    public Response cancelReservation(
            @PathParam("id") int reservationId,
            @QueryParam("userId") int userId) {

        try {
            if (userId <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("userId parameter is required"))
                        .build();
            }

            User user = userDAO.findById(userId);
            if (user == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("User not found"))
                        .build();
            }

            boolean cancelled = reservationService.cancelReservation(reservationId, userId, user.isAdmin());

            if (cancelled) {
                return Response.ok(ApiResponse.success("Reservation cancelled successfully", null)).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Reservation not found or already cancelled"))
                        .build();
            }

        } catch (SecurityException e) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(ApiResponse.error(e.getMessage()))
                    .build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }
}
