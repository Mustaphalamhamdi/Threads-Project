package com.reservation.client.ui;

import com.reservation.client.service.ServiceConnector;
import com.reservation.common.model.Room;
import com.reservation.common.model.RoomType;
import com.google.gson.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel for displaying and filtering rooms.
 */
public class RoomListPanel extends JPanel {
    private final ServiceConnector.RestClient restClient;
    private final JTable roomTable;
    private final DefaultTableModel tableModel;
    private final JComboBox<String> typeFilter;
    private final JSpinner capacityFilter;
    private final JButton refreshButton;
    private final JButton checkAvailabilityButton;
    private RoomSelectionCallback callback;
    private List<Room> currentRooms = new ArrayList<>();

    public RoomListPanel(ServiceConnector.RestClient restClient) {
        this.restClient = restClient;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Rooms"));

        filterPanel.add(new JLabel("Type:"));
        typeFilter = new JComboBox<>(new String[]{"All", "SMALL", "MEDIUM", "LARGE"});
        filterPanel.add(typeFilter);

        filterPanel.add(Box.createHorizontalStrut(20));
        filterPanel.add(new JLabel("Min Capacity:"));
        capacityFilter = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
        filterPanel.add(capacityFilter);

        filterPanel.add(Box.createHorizontalStrut(20));
        refreshButton = new JButton("Refresh");
        filterPanel.add(refreshButton);

        add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Type", "Capacity", "Equipment"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        roomTable = new JTable(tableModel);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        roomTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        roomTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        roomTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        roomTable.getColumnModel().getColumn(4).setPreferredWidth(300);

        JScrollPane scrollPane = new JScrollPane(roomTable);
        add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        checkAvailabilityButton = new JButton("Check Availability");
        checkAvailabilityButton.setEnabled(false);
        buttonPanel.add(checkAvailabilityButton);

        JButton selectButton = new JButton("Select Room");
        selectButton.setEnabled(false);
        buttonPanel.add(selectButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Listeners
        refreshButton.addActionListener(e -> loadRooms());
        typeFilter.addActionListener(e -> loadRooms());

        roomTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = roomTable.getSelectedRow() >= 0;
            checkAvailabilityButton.setEnabled(hasSelection);
            selectButton.setEnabled(hasSelection);
        });

        checkAvailabilityButton.addActionListener(e -> showAvailabilityDialog());
        selectButton.addActionListener(e -> {
            Room room = getSelectedRoom();
            if (room != null && callback != null) {
                callback.onRoomSelected(room);
            }
        });

        // Initial load
        loadRooms();
    }

    public void setCallback(RoomSelectionCallback callback) {
        this.callback = callback;
    }

    public void loadRooms() {
        SwingWorker<List<Room>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Room> doInBackground() throws Exception {
                String endpoint = "/api/rooms";
                String selectedType = (String) typeFilter.getSelectedItem();
                if (selectedType != null && !selectedType.equals("All")) {
                    endpoint = "/api/rooms/type/" + selectedType;
                }

                String response = restClient.get(endpoint);
                return parseRoomsFromJson(response);
            }

            @Override
            protected void done() {
                try {
                    currentRooms = get();
                    int minCapacity = (Integer) capacityFilter.getValue();

                    tableModel.setRowCount(0);
                    for (Room room : currentRooms) {
                        if (room.getCapacity() >= minCapacity) {
                            tableModel.addRow(new Object[]{
                                    room.getId(),
                                    room.getName(),
                                    room.getRoomType().name(),
                                    room.getCapacity(),
                                    room.getEquipmentList()
                            });
                        }
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(RoomListPanel.this,
                            "Failed to load rooms: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private Room getSelectedRoom() {
        int row = roomTable.getSelectedRow();
        if (row >= 0) {
            int id = (Integer) tableModel.getValueAt(row, 0);
            return currentRooms.stream()
                    .filter(r -> r.getId() == id)
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    private void showAvailabilityDialog() {
        Room room = getSelectedRoom();
        if (room == null) return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Check Availability - " + room.getName(), true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Date picker (simple text field for yyyy-MM-dd)
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Date (yyyy-MM-dd):"), gbc);
        JTextField dateField = new JTextField(java.time.LocalDate.now().toString(), 12);
        gbc.gridx = 1;
        dialog.add(dateField, gbc);

        // Start time
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Start Time (HH:mm):"), gbc);
        JTextField startField = new JTextField("09:00", 8);
        gbc.gridx = 1;
        dialog.add(startField, gbc);

        // End time
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("End Time (HH:mm):"), gbc);
        JTextField endField = new JTextField("10:00", 8);
        gbc.gridx = 1;
        dialog.add(endField, gbc);

        // Result label
        JLabel resultLabel = new JLabel(" ");
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        dialog.add(resultLabel, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton checkBtn = new JButton("Check");
        JButton closeBtn = new JButton("Close");
        btnPanel.add(checkBtn);
        btnPanel.add(closeBtn);
        gbc.gridy = 4;
        dialog.add(btnPanel, gbc);

        closeBtn.addActionListener(e -> dialog.dispose());
        checkBtn.addActionListener(e -> {
            String date = dateField.getText().trim();
            String startTime = startField.getText().trim();
            String endTime = endField.getText().trim();

            checkBtn.setEnabled(false);
            resultLabel.setText("Checking...");
            resultLabel.setForeground(Color.BLUE);

            SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    String endpoint = String.format("/api/rooms/%d/availability?date=%s&startTime=%s&endTime=%s",
                            room.getId(), date, startTime, endTime);
                    String response = restClient.get(endpoint);
                    return response.contains("\"available\":true");
                }

                @Override
                protected void done() {
                    checkBtn.setEnabled(true);
                    try {
                        boolean available = get();
                        if (available) {
                            resultLabel.setText("Room is AVAILABLE for this time slot");
                            resultLabel.setForeground(new Color(0, 128, 0));
                        } else {
                            resultLabel.setText("Room is NOT available - already booked");
                            resultLabel.setForeground(Color.RED);
                        }
                    } catch (Exception ex) {
                        resultLabel.setText("Error: " + ex.getMessage());
                        resultLabel.setForeground(Color.RED);
                    }
                }
            };
            worker.execute();
        });

        dialog.setVisible(true);
    }

    private List<Room> parseRoomsFromJson(String json) {
        List<Room> rooms = new ArrayList<>();

        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (!root.get("success").getAsBoolean()) {
                return rooms;
            }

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
                if (obj.has("description") && !obj.get("description").isJsonNull()) {
                    room.setDescription(obj.get("description").getAsString());
                }
                rooms.add(room);
            }
        } catch (Exception e) {
            System.err.println("Error parsing rooms JSON: " + e.getMessage());
        }

        return rooms;
    }

    public interface RoomSelectionCallback {
        void onRoomSelected(Room room);
    }
}
