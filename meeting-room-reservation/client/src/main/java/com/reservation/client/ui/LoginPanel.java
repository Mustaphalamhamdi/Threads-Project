package com.reservation.client.ui;

import com.reservation.client.service.SOAPClient;
import com.reservation.common.model.User;

import javax.swing.*;
import java.awt.*;

/**
 * Login panel for user authentication.
 */
public class LoginPanel extends JPanel {
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final JButton registerButton;
    private final JLabel statusLabel;
    private final SOAPClient soapClient;
    private LoginCallback callback;

    public LoginPanel() {
        this.soapClient = new SOAPClient();
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("Room Reservation System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Systeme de Gestion de Reservation de Salles", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        gbc.gridy = 1;
        add(subtitleLabel, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        add(new JLabel("Username:"), gbc);

        usernameField = new JTextField(20);
        gbc.gridx = 1;
        add(usernameField, gbc);

        // Password
        gbc.gridy = 3;
        gbc.gridx = 0;
        add(new JLabel("Password:"), gbc);

        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        add(passwordField, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(buttonPanel, gbc);

        // Status label
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setForeground(Color.RED);
        gbc.gridy = 5;
        add(statusLabel, gbc);

        // Action listeners
        loginButton.addActionListener(e -> performLogin());
        registerButton.addActionListener(e -> showRegisterDialog());

        // Enter key to login
        passwordField.addActionListener(e -> performLogin());
    }

    public void setCallback(LoginCallback callback) {
        this.callback = callback;
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password");
            return;
        }

        loginButton.setEnabled(false);
        statusLabel.setText("Logging in...");
        statusLabel.setForeground(Color.BLUE);

        // Perform login in background thread
        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return soapClient.authenticate(username, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                try {
                    User user = get();
                    if (user != null && user.getId() > 0) {
                        statusLabel.setText("Login successful!");
                        statusLabel.setForeground(new Color(0, 128, 0));
                        if (callback != null) {
                            callback.onLoginSuccess(user);
                        }
                    } else {
                        showError("Invalid username or password");
                    }
                } catch (Exception e) {
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("Connection refused")) {
                        showError("Cannot connect to server");
                    } else {
                        showError(msg != null ? msg : "Login failed");
                    }
                }
            }
        };
        worker.execute();
    }

    private void showRegisterDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Register", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField regUsername = new JTextField(20);
        JPasswordField regPassword = new JPasswordField(20);
        JPasswordField regConfirmPassword = new JPasswordField(20);
        JTextField regEmail = new JTextField(20);
        JTextField regFullName = new JTextField(20);
        JLabel regStatus = new JLabel(" ");
        regStatus.setForeground(Color.RED);

        // Add fields
        String[] labels = {"Username:", "Password:", "Confirm Password:", "Email:", "Full Name:"};
        JComponent[] fields = {regUsername, regPassword, regConfirmPassword, regEmail, regFullName};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            dialog.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            dialog.add(fields[i], gbc);
        }

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton registerBtn = new JButton("Register");
        JButton cancelBtn = new JButton("Cancel");
        btnPanel.add(registerBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0;
        gbc.gridy = labels.length;
        gbc.gridwidth = 2;
        dialog.add(btnPanel, gbc);

        gbc.gridy = labels.length + 1;
        dialog.add(regStatus, gbc);

        // Actions
        cancelBtn.addActionListener(e -> dialog.dispose());
        registerBtn.addActionListener(e -> {
            String uname = regUsername.getText().trim();
            String pwd = new String(regPassword.getPassword());
            String confirmPwd = new String(regConfirmPassword.getPassword());
            String email = regEmail.getText().trim();
            String fullName = regFullName.getText().trim();

            if (uname.isEmpty() || pwd.isEmpty()) {
                regStatus.setText("Username and password are required");
                return;
            }
            if (!pwd.equals(confirmPwd)) {
                regStatus.setText("Passwords do not match");
                return;
            }
            if (pwd.length() < 4) {
                regStatus.setText("Password must be at least 4 characters");
                return;
            }

            registerBtn.setEnabled(false);
            regStatus.setText("Registering...");
            regStatus.setForeground(Color.BLUE);

            SwingWorker<User, Void> worker = new SwingWorker<>() {
                @Override
                protected User doInBackground() throws Exception {
                    return soapClient.register(uname, pwd, email, fullName);
                }

                @Override
                protected void done() {
                    registerBtn.setEnabled(true);
                    try {
                        User user = get();
                        if (user != null && user.getId() > 0) {
                            JOptionPane.showMessageDialog(dialog,
                                    "Registration successful! You can now login.",
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
                            dialog.dispose();
                            usernameField.setText(uname);
                            passwordField.setText("");
                        }
                    } catch (Exception ex) {
                        regStatus.setForeground(Color.RED);
                        regStatus.setText(ex.getMessage() != null ? ex.getMessage() : "Registration failed");
                    }
                }
            };
            worker.execute();
        });

        dialog.setVisible(true);
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setForeground(Color.RED);
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        statusLabel.setText(" ");
    }

    public interface LoginCallback {
        void onLoginSuccess(User user);
    }
}
