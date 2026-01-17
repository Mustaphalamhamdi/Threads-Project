package com.reservation.client.ui;

import com.reservation.client.service.ServiceConnector;
import com.reservation.client.socket.NotificationClient;
import com.reservation.common.dto.NotificationMessage;
import com.reservation.common.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main dashboard window with tabbed interface for all features.
 */
public class MainDashboard extends JFrame implements NotificationClient.NotificationListener {
    private User currentUser;
    private final ServiceConnector serviceConnector;
    private NotificationClient notificationClient;

    private JTabbedPane mainTabs;
    private RoomListPanel roomListPanel;
    private ReservationPanel reservationPanel;
    private MyReservationsPanel myReservationsPanel;
    private AdminPanel adminPanel;

    private JLabel statusLabel;
    private JLabel userLabel;
    private JLabel notificationLabel;

    public MainDashboard(User user) {
        this.currentUser = user;
        this.serviceConnector = new ServiceConnector();

        setTitle("Room Reservation System - " + user.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        initComponents();
        connectServices();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cleanup();
            }
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Top panel with user info and logout
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // Main tabbed pane
        mainTabs = new JTabbedPane();

        // Create panels
        roomListPanel = new RoomListPanel(serviceConnector.getRestClient());
        reservationPanel = new ReservationPanel(serviceConnector.getRestClient());
        reservationPanel.setCurrentUser(currentUser);

        myReservationsPanel = new MyReservationsPanel(serviceConnector.getRestClient());
        myReservationsPanel.setCurrentUser(currentUser);

        // Add tabs
        mainTabs.addTab("Browse Rooms", new ImageIcon(), roomListPanel, "View available rooms");
        mainTabs.addTab("New Reservation", new ImageIcon(), reservationPanel, "Make a new reservation");
        mainTabs.addTab("My Reservations", new ImageIcon(), myReservationsPanel, "View and manage your reservations");

        // Admin tab (only for admins)
        if (currentUser.isAdmin()) {
            adminPanel = new AdminPanel(serviceConnector.getRestClient());
            adminPanel.setCurrentUser(currentUser);
            mainTabs.addTab("Admin Panel", new ImageIcon(), adminPanel, "Administration tools");
        }

        add(mainTabs, BorderLayout.CENTER);

        // Bottom status bar
        JPanel statusBar = createStatusBar();
        add(statusBar, BorderLayout.SOUTH);

        // Tab change listener to refresh data
        mainTabs.addChangeListener(e -> {
            int selectedIndex = mainTabs.getSelectedIndex();
            String tabTitle = mainTabs.getTitleAt(selectedIndex);

            switch (tabTitle) {
                case "Browse Rooms":
                    roomListPanel.loadRooms();
                    break;
                case "My Reservations":
                    myReservationsPanel.loadReservations();
                    break;
                case "New Reservation":
                    reservationPanel.loadRooms();
                    break;
            }
        });
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        panel.setBackground(new Color(41, 128, 185));

        // Left: Title
        JLabel titleLabel = new JLabel("Room Reservation System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, BorderLayout.WEST);

        // Right: User info and logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);

        userLabel = new JLabel(currentUser.getFullName() +
                (currentUser.isAdmin() ? " (Admin)" : ""));
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());

        rightPanel.add(userLabel);
        rightPanel.add(logoutButton);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // Left: Connection status
        statusLabel = new JLabel("Connecting...");
        statusLabel.setForeground(Color.ORANGE);
        panel.add(statusLabel, BorderLayout.WEST);

        // Right: Notification area
        notificationLabel = new JLabel(" ");
        notificationLabel.setForeground(Color.BLUE);
        panel.add(notificationLabel, BorderLayout.EAST);

        return panel;
    }

    private void connectServices() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            boolean rmiConnected = false;
            boolean socketConnected = false;

            @Override
            protected Void doInBackground() {
                // Connect to RMI
                rmiConnected = serviceConnector.connectRMI();

                // Connect to notification server
                notificationClient = new NotificationClient();
                notificationClient.addListener(MainDashboard.this);
                socketConnected = notificationClient.connect();

                return null;
            }

            @Override
            protected void done() {
                StringBuilder status = new StringBuilder();
                if (rmiConnected) {
                    status.append("RMI: OK | ");
                } else {
                    status.append("RMI: Failed | ");
                }
                if (socketConnected) {
                    status.append("Notifications: Connected");
                    statusLabel.setForeground(new Color(0, 128, 0));
                } else {
                    status.append("Notifications: Disconnected");
                    statusLabel.setForeground(Color.ORANGE);
                }
                statusLabel.setText(status.toString());
            }
        };
        worker.execute();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            cleanup();
            dispose();

            // Show login window again
            SwingUtilities.invokeLater(() -> {
                JFrame loginFrame = new JFrame("Room Reservation - Login");
                loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                loginFrame.setSize(450, 350);
                loginFrame.setLocationRelativeTo(null);

                LoginPanel loginPanel = new LoginPanel();
                loginPanel.setCallback(user -> {
                    loginFrame.dispose();
                    MainDashboard dashboard = new MainDashboard(user);
                    dashboard.setVisible(true);
                });

                loginFrame.add(loginPanel);
                loginFrame.setVisible(true);
            });
        }
    }

    private void cleanup() {
        if (notificationClient != null) {
            notificationClient.disconnect();
        }
    }

    // NotificationListener implementation
    @Override
    public void onNotification(NotificationMessage message) {
        SwingUtilities.invokeLater(() -> {
            String text = message.getMessage();
            notificationLabel.setText(text);

            // Show popup for important notifications
            if (message.getType() == NotificationMessage.NotificationType.ROOM_BOOKED ||
                    message.getType() == NotificationMessage.NotificationType.ROOM_CANCELLED) {

                // Refresh current tab data
                int selectedIndex = mainTabs.getSelectedIndex();
                String tabTitle = mainTabs.getTitleAt(selectedIndex);
                if ("Browse Rooms".equals(tabTitle)) {
                    roomListPanel.loadRooms();
                } else if ("My Reservations".equals(tabTitle)) {
                    myReservationsPanel.loadReservations();
                }

                // Show notification toast
                showNotificationToast(message);
            }

            // Clear notification after 5 seconds
            Timer timer = new Timer(5000, e -> notificationLabel.setText(" "));
            timer.setRepeats(false);
            timer.start();
        });
    }

    @Override
    public void onDisconnected() {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("Notifications: Disconnected");
            statusLabel.setForeground(Color.RED);
        });
    }

    private void showNotificationToast(NotificationMessage message) {
        // Create a simple toast notification
        JDialog toast = new JDialog(this);
        toast.setUndecorated(true);
        toast.setLayout(new BorderLayout());

        JPanel content = new JPanel(new BorderLayout(10, 5));
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        Color bgColor = message.getType() == NotificationMessage.NotificationType.ROOM_BOOKED ?
                new Color(232, 245, 233) : new Color(255, 235, 238);
        content.setBackground(bgColor);

        JLabel iconLabel = new JLabel(message.getType() == NotificationMessage.NotificationType.ROOM_BOOKED ?
                "Reservation" : "Cancellation");
        iconLabel.setFont(new Font("Arial", Font.BOLD, 12));
        content.add(iconLabel, BorderLayout.NORTH);

        JLabel msgLabel = new JLabel("<html><body style='width: 250px'>" + message.getMessage() + "</body></html>");
        content.add(msgLabel, BorderLayout.CENTER);

        toast.add(content);
        toast.pack();

        // Position at bottom-right of main window
        Point location = getLocationOnScreen();
        Dimension size = getSize();
        toast.setLocation(
                location.x + size.width - toast.getWidth() - 20,
                location.y + size.height - toast.getHeight() - 50
        );

        toast.setVisible(true);

        // Auto-hide after 4 seconds
        Timer timer = new Timer(4000, e -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }
}
