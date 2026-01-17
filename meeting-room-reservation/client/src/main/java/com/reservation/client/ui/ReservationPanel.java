package com.reservation.client.ui;

import com.reservation.client.service.SOAPClient;
import com.reservation.client.service.ServiceConnector;
import com.reservation.common.model.Room;
import com.reservation.common.model.RoomType;
import com.reservation.common.model.User;
import com.google.gson.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

/**
 * Panel for making new reservations.
 */
public class ReservationPanel extends JPanel {
    private final ServiceConnector.RestClient restClient;
    private final SOAPClient soapClient;
    private User currentUser;

    private JComboBox<RoomItem> roomComboBox;
    private JTextField dateField;
    private JComboBox<String> startTimeCombo;
    private JComboBox<String> endTimeCombo;
    private JTextField titleField;
    private JTextArea notesArea;
    private JButton checkAvailabilityButton;
    private JButton reserveButton;
    private JLabel statusLabel;
    private JPanel availabilityPanel;

    private List<Room> allRooms = new ArrayList<>();

    public ReservationPanel(ServiceConnector.RestClient restClient) {
        this.restClient = restClient;
        this.soapClient = new SOAPClient();
        initComponents();
        loadRooms();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Main form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("New Reservation"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Room selection
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Room:"), gbc);
        roomComboBox = new JComboBox<>();
        roomComboBox.setPreferredSize(new Dimension(300, 25));
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(roomComboBox, gbc);

        // Date
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Date (yyyy-MM-dd):"), gbc);
        dateField = new JTextField(LocalDate.now().toString(), 12);
        gbc.gridx = 1;
        formPanel.add(dateField, gbc);

        // Time slots
        String[] timeSlots = generateTimeSlots();

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Start Time:"), gbc);
        startTimeCombo = new JComboBox<>(timeSlots);
        startTimeCombo.setSelectedItem("09:00");
        gbc.gridx = 1;
        formPanel.add(startTimeCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("End Time:"), gbc);
        endTimeCombo = new JComboBox<>(timeSlots);
        endTimeCombo.setSelectedItem("10:00");
        gbc.gridx = 1;
        formPanel.add(endTimeCombo, gbc);

        // Title
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Meeting Title:"), gbc);
        titleField = new JTextField(20);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(titleField, gbc);

        // Notes
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Notes:"), gbc);
        notesArea = new JTextArea(3, 20);
        notesArea.setLineWrap(true);
        JScrollPane notesScroll = new JScrollPane(notesArea);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(notesScroll, gbc);

        // Buttons
        row++;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        checkAvailabilityButton = new JButton("Check Availability");
        reserveButton = new JButton("Make Reservation");
        reserveButton.setBackground(new Color(46, 125, 50));
        reserveButton.setForeground(Color.WHITE);
        buttonPanel.add(checkAvailabilityButton);
        buttonPanel.add(reserveButton);

        gbc.gridx = 1; gbc.gridy = row; gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        // Status label
        row++;
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3;
        formPanel.add(statusLabel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Availability info panel
        availabilityPanel = new JPanel();
        availabilityPanel.setLayout(new BoxLayout(availabilityPanel, BoxLayout.Y_AXIS));
        availabilityPanel.setBorder(BorderFactory.createTitledBorder("Availability Info"));

        JScrollPane availScroll = new JScrollPane(availabilityPanel);
        availScroll.setPreferredSize(new Dimension(400, 200));
        add(availScroll, BorderLayout.CENTER);

        // Listeners
        checkAvailabilityButton.addActionListener(e -> checkAvailability());
        reserveButton.addActionListener(e -> makeReservation());
        roomComboBox.addActionListener(e -> clearAvailability());
    }

    private String[] generateTimeSlots() {
        List<String> slots = new ArrayList<>();
        for (int hour = 8; hour <= 18; hour++) {
            slots.add(String.format("%02d:00", hour));
            if (hour < 18) {
                slots.add(String.format("%02d:30", hour));
            }
        }
        return slots.toArray(new String[0]);
    }

    public void loadRooms() {
        SwingWorker<List<Room>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Room> doInBackground() throws Exception {
                String response = restClient.get("/api/rooms");
                return parseRoomsFromJson(response);
            }

            @Override
            protected void done() {
                try {
                    allRooms = get();
                    roomComboBox.removeAllItems();
                    for (Room room : allRooms) {
                        roomComboBox.addItem(new RoomItem(room));
                    }
                } catch (Exception e) {
                    showError("Failed to load rooms: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void checkAvailability() {
        RoomItem item = (RoomItem) roomComboBox.getSelectedItem();
        if (item == null) {
            showError("Please select a room");
            return;
        }

        String date = dateField.getText().trim();
        String startTime = (String) startTimeCombo.getSelectedItem();
        String endTime = (String) endTimeCombo.getSelectedItem();

        checkAvailabilityButton.setEnabled(false);
        statusLabel.setText("Checking availability...");
        statusLabel.setForeground(Color.BLUE);

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                String endpoint = String.format("/api/rooms/%d/availability?date=%s&startTime=%s&endTime=%s",
                        item.room.getId(), date, startTime, endTime);
                return restClient.get(endpoint);
            }

            @Override
            protected void done() {
                checkAvailabilityButton.setEnabled(true);
                try {
                    String response = get();
                    displayAvailabilityResult(response);
                } catch (Exception e) {
                    showError("Error checking availability: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void displayAvailabilityResult(String response) {
        availabilityPanel.removeAll();

        try {
            JsonObject root = JsonParser.parseString(response).getAsJsonObject();
            JsonObject data = root.getAsJsonObject("data");
            boolean available = data.get("available").getAsBoolean();

            JLabel resultLabel = new JLabel();
            resultLabel.setFont(new Font("Arial", Font.BOLD, 14));
            resultLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            if (available) {
                resultLabel.setText("AVAILABLE - Room is free for this time slot");
                resultLabel.setForeground(new Color(0, 128, 0));
                statusLabel.setText("Room is available!");
                statusLabel.setForeground(new Color(0, 128, 0));
            } else {
                resultLabel.setText("NOT AVAILABLE - Room is already booked");
                resultLabel.setForeground(Color.RED);
                statusLabel.setText("Room is not available");
                statusLabel.setForeground(Color.RED);

                // Show suggested time slots
                if (data.has("suggestedTimeSlots") && !data.get("suggestedTimeSlots").isJsonNull()) {
                    JsonArray suggestions = data.getAsJsonArray("suggestedTimeSlots");
                    if (suggestions.size() > 0) {
                        JLabel sugLabel = new JLabel("Suggested alternative time slots:");
                        sugLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                        availabilityPanel.add(Box.createVerticalStrut(10));
                        availabilityPanel.add(sugLabel);

                        for (JsonElement el : suggestions) {
                            JLabel slot = new JLabel("  - " + el.getAsString());
                            slot.setAlignmentX(Component.LEFT_ALIGNMENT);
                            availabilityPanel.add(slot);
                        }
                    }
                }
            }

            availabilityPanel.add(resultLabel);

        } catch (Exception e) {
            showError("Error parsing response");
        }

        availabilityPanel.revalidate();
        availabilityPanel.repaint();
    }

    private void makeReservation() {
        if (currentUser == null) {
            showError("Please login first");
            return;
        }

        RoomItem item = (RoomItem) roomComboBox.getSelectedItem();
        if (item == null) {
            showError("Please select a room");
            return;
        }

        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showError("Please enter a meeting title");
            return;
        }

        String date = dateField.getText().trim();
        String startTime = (String) startTimeCombo.getSelectedItem();
        String endTime = (String) endTimeCombo.getSelectedItem();
        String notes = notesArea.getText().trim();

        // Validate times
        if (startTime.compareTo(endTime) >= 0) {
            showError("End time must be after start time");
            return;
        }

        reserveButton.setEnabled(false);
        statusLabel.setText("Creating reservation...");
        statusLabel.setForeground(Color.BLUE);

        SwingWorker<Map<String, Object>, Void> worker = new SwingWorker<>() {
            @Override
            protected Map<String, Object> doInBackground() throws Exception {
                return soapClient.createReservation(
                        currentUser.getId(),
                        item.room.getId(),
                        title, date, startTime, endTime, notes
                );
            }

            @Override
            protected void done() {
                reserveButton.setEnabled(true);
                try {
                    Map<String, Object> result = get();
                    if ((Boolean) result.get("success")) {
                        statusLabel.setText("Reservation created successfully!");
                        statusLabel.setForeground(new Color(0, 128, 0));
                        JOptionPane.showMessageDialog(ReservationPanel.this,
                                "Reservation created successfully!\nRoom: " + item.room.getName() +
                                        "\nDate: " + date + "\nTime: " + startTime + " - " + endTime,
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                    } else {
                        showError((String) result.get("message"));
                    }
                } catch (Exception e) {
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("Conflict")) {
                        showError("Room is not available for this time slot");
                    } else {
                        showError(msg != null ? msg : "Failed to create reservation");
                    }
                }
            }
        };
        worker.execute();
    }

    private void clearForm() {
        titleField.setText("");
        notesArea.setText("");
        clearAvailability();
    }

    private void clearAvailability() {
        availabilityPanel.removeAll();
        availabilityPanel.revalidate();
        availabilityPanel.repaint();
        statusLabel.setText(" ");
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setForeground(Color.RED);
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
                rooms.add(room);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rooms;
    }

    // Helper class for room combo box
    private static class RoomItem {
        final Room room;

        RoomItem(Room room) {
            this.room = room;
        }

        @Override
        public String toString() {
            return room.getName() + " (" + room.getRoomType() + ", " + room.getCapacity() + " persons)";
        }
    }
}
