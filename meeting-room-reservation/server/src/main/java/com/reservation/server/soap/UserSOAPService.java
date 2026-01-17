package com.reservation.server.soap;

import com.reservation.common.model.User;
import com.reservation.common.model.UserRole;
import com.reservation.server.dao.UserDAO;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;
import java.sql.SQLException;
import java.util.List;

/**
 * JAX-WS SOAP Service for user management operations.
 * Handles user registration, authentication, and profile management.
 */
@WebService(serviceName = "UserService", targetNamespace = "http://soap.server.reservation.com/")
public class UserSOAPService {
    private final UserDAO userDAO;

    public UserSOAPService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Register a new user.
     */
    @WebMethod
    public UserResponse registerUser(
            @WebParam(name = "username") String username,
            @WebParam(name = "password") String password,
            @WebParam(name = "email") String email,
            @WebParam(name = "fullName") String fullName) {

        UserResponse response = new UserResponse();

        try {
            // Check if username already exists
            if (userDAO.usernameExists(username)) {
                response.setSuccess(false);
                response.setMessage("Username already exists");
                return response;
            }

            // Validate input
            if (username == null || username.trim().isEmpty()) {
                response.setSuccess(false);
                response.setMessage("Username is required");
                return response;
            }
            if (password == null || password.length() < 4) {
                response.setSuccess(false);
                response.setMessage("Password must be at least 4 characters");
                return response;
            }

            // Create user
            User user = new User(username, password, email, fullName);
            user = userDAO.create(user);

            response.setSuccess(true);
            response.setMessage("User registered successfully");
            response.setUser(user);

        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Authenticate user login.
     */
    @WebMethod
    public UserResponse authenticateUser(
            @WebParam(name = "username") String username,
            @WebParam(name = "password") String password) {

        UserResponse response = new UserResponse();

        try {
            User user = userDAO.authenticate(username, password);

            if (user != null) {
                response.setSuccess(true);
                response.setMessage("Authentication successful");
                response.setUser(user);
            } else {
                response.setSuccess(false);
                response.setMessage("Invalid username or password");
            }

        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Get user profile by ID.
     */
    @WebMethod
    public UserResponse getUserProfile(@WebParam(name = "userId") int userId) {
        UserResponse response = new UserResponse();

        try {
            User user = userDAO.findById(userId);

            if (user != null) {
                response.setSuccess(true);
                response.setMessage("User found");
                response.setUser(user);
            } else {
                response.setSuccess(false);
                response.setMessage("User not found");
            }

        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Update user profile.
     */
    @WebMethod
    public UserResponse updateProfile(
            @WebParam(name = "userId") int userId,
            @WebParam(name = "email") String email,
            @WebParam(name = "fullName") String fullName,
            @WebParam(name = "password") String password) {

        UserResponse response = new UserResponse();

        try {
            User user = userDAO.findById(userId);

            if (user == null) {
                response.setSuccess(false);
                response.setMessage("User not found");
                return response;
            }

            // Update fields
            if (email != null && !email.isEmpty()) {
                user.setEmail(email);
            }
            if (fullName != null && !fullName.isEmpty()) {
                user.setFullName(fullName);
            }
            if (password != null && !password.isEmpty()) {
                if (password.length() < 4) {
                    response.setSuccess(false);
                    response.setMessage("Password must be at least 4 characters");
                    return response;
                }
                user.setPassword(password);
            }

            boolean updated = userDAO.update(user);

            if (updated) {
                response.setSuccess(true);
                response.setMessage("Profile updated successfully");
                response.setUser(user);
            } else {
                response.setSuccess(false);
                response.setMessage("Failed to update profile");
            }

        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Get all users (admin only).
     */
    @WebMethod
    public UsersListResponse getAllUsers(@WebParam(name = "adminUserId") int adminUserId) {
        UsersListResponse response = new UsersListResponse();

        try {
            User admin = userDAO.findById(adminUserId);

            if (admin == null || admin.getRole() != UserRole.ADMIN) {
                response.setSuccess(false);
                response.setMessage("Admin access required");
                return response;
            }

            List<User> users = userDAO.findAll();
            response.setSuccess(true);
            response.setMessage("Users retrieved successfully");
            response.setUsers(users);

        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    /**
     * Delete user (admin only).
     */
    @WebMethod
    public UserResponse deleteUser(
            @WebParam(name = "adminUserId") int adminUserId,
            @WebParam(name = "userIdToDelete") int userIdToDelete) {

        UserResponse response = new UserResponse();

        try {
            User admin = userDAO.findById(adminUserId);

            if (admin == null || admin.getRole() != UserRole.ADMIN) {
                response.setSuccess(false);
                response.setMessage("Admin access required");
                return response;
            }

            if (adminUserId == userIdToDelete) {
                response.setSuccess(false);
                response.setMessage("Cannot delete your own account");
                return response;
            }

            boolean deleted = userDAO.delete(userIdToDelete);

            if (deleted) {
                response.setSuccess(true);
                response.setMessage("User deleted successfully");
            } else {
                response.setSuccess(false);
                response.setMessage("Failed to delete user");
            }

        } catch (SQLException e) {
            response.setSuccess(false);
            response.setMessage("Database error: " + e.getMessage());
        }

        return response;
    }

    // Response wrapper classes for SOAP
    public static class UserResponse {
        private boolean success;
        private String message;
        private User user;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public User getUser() { return user; }
        public void setUser(User user) { this.user = user; }
    }

    public static class UsersListResponse {
        private boolean success;
        private String message;
        private List<User> users;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public List<User> getUsers() { return users; }
        public void setUsers(List<User> users) { this.users = users; }
    }
}
