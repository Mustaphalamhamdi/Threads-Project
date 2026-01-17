package com.reservation.client;

import com.reservation.client.ui.LoginPanel;
import com.reservation.client.ui.MainDashboard;

import javax.swing.*;
import java.awt.*;

/**
 * Main entry point for the client application.
 * Launches the Swing GUI.
 */
public class ClientMain {

    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default look and feel
        }

        // Customize some UI defaults
        UIManager.put("Button.arc", 5);
        UIManager.put("Component.arc", 5);
        UIManager.put("TextComponent.arc", 5);

        // Launch GUI on EDT
        SwingUtilities.invokeLater(() -> {
            showLoginWindow();
        });
    }

    private static void showLoginWindow() {
        JFrame loginFrame = new JFrame("Room Reservation System - Login");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(500, 400);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setResizable(false);

        // Add icon if available
        try {
            // You can add a custom icon here
            // loginFrame.setIconImage(ImageIO.read(new File("icon.png")));
        } catch (Exception e) {
            // Ignore
        }

        LoginPanel loginPanel = new LoginPanel();
        loginPanel.setCallback(user -> {
            loginFrame.dispose();

            // Show main dashboard
            MainDashboard dashboard = new MainDashboard(user);
            dashboard.setVisible(true);
        });

        loginFrame.add(loginPanel);
        loginFrame.setVisible(true);

        System.out.println("===========================================");
        System.out.println("  Room Reservation System - Client");
        System.out.println("===========================================");
        System.out.println("Default credentials:");
        System.out.println("  Admin: admin / admin123");
        System.out.println("  User:  user / user123");
        System.out.println("===========================================");
    }
}
