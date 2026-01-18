package com.reservation.server.rest;

import com.reservation.common.dto.ApiResponse;
import com.reservation.common.model.User;
import com.reservation.server.dao.UserDAO;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.SQLException;

/**
 * JAX-RS REST Resource for authentication operations.
 * Provides REST API for login/register (alternative to SOAP for browser clients).
 */
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {
    private final UserDAO userDAO;

    public AuthResource() {
        this.userDAO = new UserDAO();
    }

    /**
     * Login user.
     * POST /api/auth/login
     */
    @POST
    @Path("/login")
    public Response login(LoginRequest request) {
        try {
            if (request.getUsername() == null || request.getPassword() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("Username and password are required"))
                        .build();
            }

            User user = userDAO.authenticate(request.getUsername(), request.getPassword());

            if (user != null) {
                // Don't send password back to client
                UserResponse userResponse = new UserResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getFullName(),
                    user.getRole().name()
                );
                return Response.ok(ApiResponse.success("Login successful", userResponse)).build();
            } else {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(ApiResponse.error("Invalid username or password"))
                        .build();
            }

        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Register new user.
     * POST /api/auth/register
     */
    @POST
    @Path("/register")
    public Response register(RegisterRequest request) {
        try {
            // Validate input
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("Username is required"))
                        .build();
            }
            if (request.getPassword() == null || request.getPassword().length() < 4) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("Password must be at least 4 characters"))
                        .build();
            }

            // Check if username exists
            if (userDAO.usernameExists(request.getUsername())) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(ApiResponse.error("Username already exists"))
                        .build();
            }

            // Create user
            User user = new User(
                request.getUsername(),
                request.getPassword(),
                request.getEmail(),
                request.getFullName()
            );
            user = userDAO.create(user);

            UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name()
            );

            return Response.status(Response.Status.CREATED)
                    .entity(ApiResponse.success("Registration successful", userResponse))
                    .build();

        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Database error: " + e.getMessage()))
                    .build();
        }
    }

    // Request/Response classes
    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class RegisterRequest {
        private String username;
        private String password;
        private String email;
        private String fullName;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
    }

    public static class UserResponse {
        private int id;
        private String username;
        private String email;
        private String fullName;
        private String role;

        public UserResponse(int id, String username, String email, String fullName, String role) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.fullName = fullName;
            this.role = role;
        }

        public int getId() { return id; }
        public String getUsername() { return username; }
        public String getEmail() { return email; }
        public String getFullName() { return fullName; }
        public String getRole() { return role; }
    }
}
