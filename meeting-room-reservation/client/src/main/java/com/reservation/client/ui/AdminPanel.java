package com.reservation.client.ui;

import com.reservation.client.service.ServiceConnector;
import com.reservation.common.model.*;
import com.google.gson.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin panel for managing rooms, users, and viewing all reservations.
 */
public class AdminPanel extends JPanel {
    private final ServiceConnector.RestClient restClient;
    private User currentUser;

    private JTabbedPane adminTabs;
    private JTable roomsTable;
    private JTable usersTable;
    private JTable allReservationsTable;
    private DefaultTableModel roomsModel;
    private DefaultTableModel usersModel;
    private DefaultTableModel reservationsModel;

    public AdminPanel(ServiceConnector.RestClient restClient) {
        this.restClient = restClient;
        initComponents();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (user != null && user.isAdmin()) {
            loadAllData();
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        adminTabs = new JTabbedPane();

        // Rooms management tab
        JPanel roomsPanel = createRoomsPanel();
        adminTabs.addTab("Manage Rooms", roomsPanel);

        // All reservations tab
        JPanel reservationsPanel = createReservationsPanel();
        adminTabs.addTab("All Reservations", reservationsPanel);

        // Statistics tab
        JPanel statsPanel = createStatsPanel();
        adminTabs.addTab("Statistics", statsPanel);

        add(adminTabs, BorderLayout.CENTER);
    }

    private JPanel createRoomsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addRoomBtn = new JButton("Add Room");
        JButton editRoomBtn = new JButton("Edit Room");
        JButton deleteRoomBtn = new JButton("Delete Room");
        JButton refreshBtn = new JButton("Refresh");

        toolbar.add(addRoomBtn);
        toolbar.add(editRoomBtn);
        toolbar.add(deleteRoomBtn);
        toolbar.add(Box.createHorizontalStrut(20));
        toolbar.add(refreshBtn);

        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Type", "Capacity", "Equipment", "Active"};
        roomsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomsTable = new JTable(roomsModel);
        roomsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(new JScrollPane(roomsTable), BorderLayout.CENTER);

        // Listeners
        refreshBtn.addActionListener(e -> loadRooms());
        addRoomBtn.addActionListener(e -> showAddRoomDialog());
        editRoomBtn.addActionListener(e -> {
            int row = roomsTable.getSelectedRow();
            if (row >= 0) {
                showEditRoomDialog(row);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a room to edit");
            }
        });
        deleteRoomBtn.addActionListener(e -> deleteSelectedRoom());

        return panel;
    }

    private JPanel createReservationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("Refresh");
        JButton cancelBtn = new JButton("Cancel Selected");
        cancelBtn.setForeground(Color.RED);

        toolbar.add(refreshBtn);
        toolbar.add(cancelBtn);

        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "User", "Room", "Date", "Time", "Title", "Status"};
        reservationsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        allReservationsTable = new JTable(reservationsModel);
        allReservationsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(new JScrollPane(allReservationsTable), BorderLayout.CENTER);

        // Listeners
        refreshBtn.addActionListener(e -> loadAllReservations());
        cancelBtn.addActionListener(e -> cancelSelectedReservation());

        return panel;
    }

    private void cancelSelectedReservation() {
        int row = allReservationsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to cancel");
            return;
        }

        int reservationId = (Integer) reservationsModel.getValueAt(row, 0);
        String status = (String) reservationsModel.getValueAt(row, 6);

        if (!"ACTIVE".equals(status)) {
            JOptionPane.showMessageDialog(this, "Only active reservations can be cancelled", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel this reservation?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return restClient.delete("/api/reservations/" + reservationId + "?userId=" + currentUser.getId());
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    if (response.contains("\"success\":true")) {
                        JOptionPane.showMessageDialog(AdminPanel.this, "Reservation cancelled successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadAllReservations();
                    } else {
                        JOptionPane.showMessageDialog(AdminPanel.this, "Failed to cancel reservation", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AdminPanel.this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel statsContent = new JPanel();
        statsContent.setLayout(new BoxLayout(statsContent, BoxLayout.Y_AXIS));
        statsContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("System Statistics");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsContent.add(titleLabel);
        statsContent.add(Box.createVerticalStrut(20));

        // Stats will be populated dynamically
        JLabel totalRoomsLabel = new JLabel("Total Rooms: Loading...");
        totalRoomsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsContent.add(totalRoomsLabel);

        JLabel totalUsersLabel = new JLabel("Total Users: Loading...");
        totalUsersLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsContent.add(totalUsersLabel);

        JLabel totalReservationsLabel = new JLabel("Total Reservations: Loading...");
        totalReservationsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsContent.add(totalReservationsLabel);

        statsContent.add(Box.createVerticalStrut(20));

        JLabel roomBreakdownTitle = new JLabel("Rooms by Type:");
        roomBreakdownTitle.setFont(new Font("Arial", Font.BOLD, 14));
        roomBreakdownTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsContent.add(roomBreakdownTitle);

        JLabel smallRoomsLabel = new JLabel("  SMALL: -");
        smallRoomsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsContent.add(smallRoomsLabel);

        JLabel mediumRoomsLabel = new JLabel("  MEDIUM: -");
        mediumRoomsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsContent.add(mediumRoomsLabel);

        JLabel largeRoomsLabel = new JLabel("  LARGE: -");
        largeRoomsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsContent.add(largeRoomsLabel);

        // Refresh button
        JButton refreshStatsBtn = new JButton("Refresh Statistics");
        refreshStatsBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsContent.add(Box.createVerticalStrut(20));
        statsContent.add(refreshStatsBtn);

        refreshStatsBtn.addActionListener(e -> loadStatistics(
                totalRoomsLabel, totalUsersLabel, totalReservationsLabel,
                smallRoomsLabel, mediumRoomsLabel, largeRoomsLabel));

        panel.add(statsContent, BorderLayout.NORTH);

        return panel;
    }

    private void loadAllData() {
        loadRooms();
        loadAllReservations();
    }

    private void loadRooms() {
        SwingWorker<List<Room>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Room> doInBackground() throws Exception {
                String response = restClient.get("/api/rooms");
                return parseRoomsFromJson(response);
            }

            @Override
            protected void done() {
                try {
                    List<Room> rooms = get();
                    roomsModel.setRowCount(0);
                    for (Room room : rooms) {
                        roomsModel.addRow(new Object[]{
                                room.getId(),
                                room.getName(),
                                room.getRoomType().name(),
                                room.getCapacity(),
                                room.getEquipmentList(),
                                room.isActive() ? "Yes" : "No"
                        });
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(AdminPanel.this,
                            "Failed to load rooms: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void loadAllReservations() {
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                // Use admin endpoint to get ALL reservations
                return restClient.get("/api/reservations/all?adminUserId=" + currentUser.getId());
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    List<Reservation> reservations = parseReservationsFromJson(response);
                    reservationsModel.setRowCount(0);
                    for (Reservation res : reservations) {
                        String timeSlot = "";
                        if (res.getStartTime() != null && res.getEndTime() != null) {
                            timeSlot = res.getStartTime().toString().substring(0, 5) + " - " +
                                    res.getEndTime().toString().substring(0, 5);
                        }
                        reservationsModel.addRow(new Object[]{
                                res.getId(),
                                res.getUserName() != null ? res.getUserName() : "User " + res.getUserId(),
                                res.getRoomName() != null ? res.getRoomName() : "Room " + res.getRoomId(),
                                res.getReservationDate() != null ? res.getReservationDate().toString() : "",
                                timeSlot,
                                res.getTitle(),
                                res.getStatus() != null ? res.getStatus().name() : "ACTIVE"
                        });
                    }
                } catch (Exception e) {
                    // Silent fail for admin view
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadStatistics(JLabel totalRooms, JLabel totalUsers, JLabel totalReservations,
                                JLabel smallRooms, JLabel mediumRooms, JLabel largeRooms) {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int roomCount = 0, smallCount = 0, mediumCount = 0, largeCount = 0;

            @Override
            protected Void doInBackground() throws Exception {
                String response = restClient.get("/api/rooms");
                List<Room> rooms = parseRoomsFromJson(response);
                roomCount = rooms.size();
                for (Room room : rooms) {
                    switch (room.getRoomType()) {
                        case SMALL: smallCount++; break;
                        case MEDIUM: mediumCount++; break;
                        case LARGE: largeCount++; break;
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                totalRooms.setText("Total Rooms: " + roomCount);
                totalUsers.setText("Total Users: (requires admin API)");
                totalReservations.setText("Total Reservations: " + reservationsModel.getRowCount());
                smallRooms.setText("  SMALL: " + smallCount);
                mediumRooms.setText("  MEDIUM: " + mediumCount);
                largeRooms.setText("  LARGE: " + largeCount);
            }
        };
        worker.execute();
    }

    private void showAddRoomDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Room", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(450, 450);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Room Name
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Room Name:"), gbc);
        JTextField nameField = new JTextField(20);
        gbc.gridx = 1;
        dialog.add(nameField, gbc);

        // Room Type
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Room Type:"), gbc);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"SMALL", "MEDIUM", "LARGE"});
        gbc.gridx = 1;
        dialog.add(typeCombo, gbc);

        // Capacity
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Capacity:"), gbc);
        JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(6, 1, 100, 1));
        gbc.gridx = 1;
        dialog.add(capacitySpinner, gbc);

        // Equipment checkboxes
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        dialog.add(new JLabel("Equipment:"), gbc);

        JCheckBox whiteboardCheck = new JCheckBox("Whiteboard");
        JCheckBox projectorCheck = new JCheckBox("Projector");
        JCheckBox videoConfCheck = new JCheckBox("Video Conference");
        JCheckBox microphoneCheck = new JCheckBox("Microphone");
        JCheckBox screenCheck = new JCheckBox("Presentation Screen");

        JPanel equipmentPanel = new JPanel(new GridLayout(3, 2));
        equipmentPanel.add(whiteboardCheck);
        equipmentPanel.add(projectorCheck);
        equipmentPanel.add(videoConfCheck);
        equipmentPanel.add(microphoneCheck);
        equipmentPanel.add(screenCheck);

        gbc.gridy = 4;
        dialog.add(equipmentPanel, gbc);

        // Description
        gbc.gridy = 5; gbc.gridwidth = 1;
        gbc.gridx = 0;
        dialog.add(new JLabel("Description:"), gbc);
        JTextField descField = new JTextField(20);
        gbc.gridx = 1;
        dialog.add(descField, gbc);

        // Status label
        JLabel statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.RED);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        dialog.add(statusLabel, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton createBtn = new JButton("Create Room");
        JButton cancelBtn = new JButton("Cancel");
        btnPanel.add(createBtn);
        btnPanel.add(cancelBtn);
        gbc.gridy = 7;
        dialog.add(btnPanel, gbc);

        cancelBtn.addActionListener(e -> dialog.dispose());

        createBtn.addActionListener(e -> {
            if (nameField.getText().trim().isEmpty()) {
                statusLabel.setText("Room name is required");
                return;
            }

            String json = String.format(
                    "{\"name\":\"%s\",\"roomType\":\"%s\",\"capacity\":%d,\"hasWhiteboard\":%b,\"hasProjector\":%b,\"hasVideoConference\":%b,\"hasMicrophone\":%b,\"hasPresentationScreen\":%b,\"description\":\"%s\"}",
                    nameField.getText().replace("\"", "\\\""),
                    typeCombo.getSelectedItem(),
                    (Integer) capacitySpinner.getValue(),
                    whiteboardCheck.isSelected(),
                    projectorCheck.isSelected(),
                    videoConfCheck.isSelected(),
                    microphoneCheck.isSelected(),
                    screenCheck.isSelected(),
                    descField.getText().replace("\"", "\\\"")
            );

            createBtn.setEnabled(false);
            statusLabel.setText("Creating room...");
            statusLabel.setForeground(Color.BLUE);

            SwingWorker<String, Void> worker = new SwingWorker<>() {
                @Override
                protected String doInBackground() throws Exception {
                    return restClient.post("/api/rooms?adminUserId=" + currentUser.getId(), json);
                }

                @Override
                protected void done() {
                    createBtn.setEnabled(true);
                    try {
                        String response = get();
                        if (response.contains("\"success\":true")) {
                            JOptionPane.showMessageDialog(dialog, "Room created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            dialog.dispose();
                            loadRooms();
                        } else {
                            statusLabel.setText("Failed to create room");
                            statusLabel.setForeground(Color.RED);
                        }
                    } catch (Exception ex) {
                        statusLabel.setText("Error: " + ex.getMessage());
                        statusLabel.setForeground(Color.RED);
                    }
                }
            };
            worker.execute();
        });

        dialog.setVisible(true);
    }

    private void showEditRoomDialog(int row) {
        int roomId = (Integer) roomsModel.getValueAt(row, 0);
        String roomName = (String) roomsModel.getValueAt(row, 1);
        String roomType = (String) roomsModel.getValueAt(row, 2);
        int capacity = (Integer) roomsModel.getValueAt(row, 3);
        String equipment = (String) roomsModel.getValueAt(row, 4);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Room", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(450, 450);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Room Name
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Room Name:"), gbc);
        JTextField nameField = new JTextField(roomName, 20);
        gbc.gridx = 1;
        dialog.add(nameField, gbc);

        // Room Type
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Room Type:"), gbc);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"SMALL", "MEDIUM", "LARGE"});
        typeCombo.setSelectedItem(roomType);
        gbc.gridx = 1;
        dialog.add(typeCombo, gbc);

        // Capacity
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Capacity:"), gbc);
        JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(capacity, 1, 100, 1));
        gbc.gridx = 1;
        dialog.add(capacitySpinner, gbc);

        // Equipment checkboxes
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        dialog.add(new JLabel("Equipment:"), gbc);

        JCheckBox whiteboardCheck = new JCheckBox("Whiteboard", equipment.contains("Whiteboard"));
        JCheckBox projectorCheck = new JCheckBox("Projector", equipment.contains("Projector"));
        JCheckBox videoConfCheck = new JCheckBox("Video Conference", equipment.contains("Video"));
        JCheckBox microphoneCheck = new JCheckBox("Microphone", equipment.contains("Microphone"));
        JCheckBox screenCheck = new JCheckBox("Presentation Screen", equipment.contains("Screen"));

        JPanel equipmentPanel = new JPanel(new GridLayout(3, 2));
        equipmentPanel.add(whiteboardCheck);
        equipmentPanel.add(projectorCheck);
        equipmentPanel.add(videoConfCheck);
        equipmentPanel.add(microphoneCheck);
        equipmentPanel.add(screenCheck);

        gbc.gridy = 4;
        dialog.add(equipmentPanel, gbc);

        // Description
        gbc.gridy = 5; gbc.gridwidth = 1;
        gbc.gridx = 0;
        dialog.add(new JLabel("Description:"), gbc);
        JTextField descField = new JTextField(20);
        gbc.gridx = 1;
        dialog.add(descField, gbc);

        // Status label
        JLabel statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.RED);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        dialog.add(statusLabel, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton saveBtn = new JButton("Save Changes");
        JButton cancelBtn = new JButton("Cancel");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);
        gbc.gridy = 7;
        dialog.add(btnPanel, gbc);

        cancelBtn.addActionListener(e -> dialog.dispose());

        saveBtn.addActionListener(e -> {
            if (nameField.getText().trim().isEmpty()) {
                statusLabel.setText("Room name is required");
                return;
            }

            String json = String.format(
                    "{\"name\":\"%s\",\"roomType\":\"%s\",\"capacity\":%d,\"hasWhiteboard\":%b,\"hasProjector\":%b,\"hasVideoConference\":%b,\"hasMicrophone\":%b,\"hasPresentationScreen\":%b,\"description\":\"%s\"}",
                    nameField.getText().replace("\"", "\\\""),
                    typeCombo.getSelectedItem(),
                    (Integer) capacitySpinner.getValue(),
                    whiteboardCheck.isSelected(),
                    projectorCheck.isSelected(),
                    videoConfCheck.isSelected(),
                    microphoneCheck.isSelected(),
                    screenCheck.isSelected(),
                    descField.getText().replace("\"", "\\\"")
            );

            saveBtn.setEnabled(false);
            statusLabel.setText("Saving changes...");
            statusLabel.setForeground(Color.BLUE);

            SwingWorker<String, Void> worker = new SwingWorker<>() {
                @Override
                protected String doInBackground() throws Exception {
                    return restClient.put("/api/rooms/" + roomId + "?adminUserId=" + currentUser.getId(), json);
                }

                @Override
                protected void done() {
                    saveBtn.setEnabled(true);
                    try {
                        String response = get();
                        if (response.contains("\"success\":true")) {
                            JOptionPane.showMessageDialog(dialog, "Room updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            dialog.dispose();
                            loadRooms();
                        } else {
                            statusLabel.setText("Failed to update room");
                            statusLabel.setForeground(Color.RED);
                        }
                    } catch (Exception ex) {
                        statusLabel.setText("Error: " + ex.getMessage());
                        statusLabel.setForeground(Color.RED);
                    }
                }
            };
            worker.execute();
        });

        dialog.setVisible(true);
    }

    private void deleteSelectedRoom() {
        int row = roomsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a room to delete");
            return;
        }

        int roomId = (Integer) roomsModel.getValueAt(row, 0);
        String roomName = (String) roomsModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete room: " + roomName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return restClient.delete("/api/rooms/" + roomId + "?adminUserId=" + currentUser.getId());
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    if (response.contains("\"success\":true")) {
                        JOptionPane.showMessageDialog(AdminPanel.this, "Room deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadRooms();
                    } else {
                        JOptionPane.showMessageDialog(AdminPanel.this, "Failed to delete room", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AdminPanel.this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private List<Room> parseRoomsFromJson(String json) {
        List<Room> rooms = new ArrayList<>();
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonArray data = root.getAsJsonArray("data");
            for (JsonElement element : data) {
                JsonObject obj = element.getAsJsonObject();
                Room room = new Room();
                room.setId(obj.get("id").getAsInt());
                room.setName(obj.get("name").getAsString());
                room.setRoomType(RoomType.valueOf(obj.get("roomType").getAsString()));
                room.setCapacity(obj.get("capacity").getAsInt());
                room.setHasWhiteboard(obj.get("hasWhiteboard").getAsBoolean());
                room.setHasProjector(obj.get("hasProjector").getAsBoolean());
                room.setHasVideoConference(obj.get("hasVideoConference").getAsBoolean());
                room.setHasMicrophone(obj.get("hasMicrophone").getAsBoolean());
                room.setHasPresentationScreen(obj.get("hasPresentationScreen").getAsBoolean());
                room.setActive(obj.has("active") ? obj.get("active").getAsBoolean() : true);
                rooms.add(room);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rooms;
    }

    private List<Reservation> parseReservationsFromJson(String json) {
        List<Reservation> reservations = new ArrayList<>();
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (!root.get("success").getAsBoolean()) {
                return reservations;
            }
            JsonArray data = root.getAsJsonArray("data");
            for (JsonElement element : data) {
                JsonObject obj = element.getAsJsonObject();
                Reservation res = new Reservation();
                res.setId(obj.get("id").getAsInt());
                res.setUserId(obj.get("userId").getAsInt());
                res.setRoomId(obj.get("roomId").getAsInt());
                if (obj.has("title") && !obj.get("title").isJsonNull()) {
                    res.setTitle(obj.get("title").getAsString());
                }
                if (obj.has("userName") && !obj.get("userName").isJsonNull()) {
                    res.setUserName(obj.get("userName").getAsString());
                }
                if (obj.has("roomName") && !obj.get("roomName").isJsonNull()) {
                    res.setRoomName(obj.get("roomName").getAsString());
                }
                if (obj.has("reservationDate") && !obj.get("reservationDate").isJsonNull()) {
                    res.setReservationDate(java.sql.Date.valueOf(obj.get("reservationDate").getAsString()));
                }
                if (obj.has("status") && !obj.get("status").isJsonNull()) {
                    res.setStatus(ReservationStatus.valueOf(obj.get("status").getAsString()));
                }
                reservations.add(res);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return reservations;
    }
}
