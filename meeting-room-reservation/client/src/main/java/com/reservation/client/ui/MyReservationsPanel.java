package com.reservation.client.ui;

import com.reservation.client.service.SOAPClient;
import com.reservation.client.service.ServiceConnector;
import com.reservation.common.model.Reservation;
import com.reservation.common.model.ReservationStatus;
import com.reservation.common.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel for viewing and managing user's reservations.
 */
public class MyReservationsPanel extends JPanel {
    private final SOAPClient soapClient;
    private final ServiceConnector.RestClient restClient;
    private User currentUser;

    private JTable reservationsTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JButton cancelButton;
    private JButton modifyButton;
    private JLabel statusLabel;

    private List<Reservation> currentReservations = new ArrayList<>();

    public MyReservationsPanel(ServiceConnector.RestClient restClient) {
        this.restClient = restClient;
        this.soapClient = new SOAPClient();
        initComponents();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadReservations();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel with buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        refreshButton = new JButton("Refresh");
        topPanel.add(refreshButton);

        statusLabel = new JLabel(" ");
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(statusLabel);

        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Room", "Date", "Time", "Title", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reservationsTable = new JTable(tableModel);
        reservationsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reservationsTable.setRowHeight(25);

        // Custom renderer for status column
        reservationsTable.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        // Column widths
        reservationsTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        reservationsTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        reservationsTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        reservationsTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        reservationsTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        reservationsTable.getColumnModel().getColumn(5).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(reservationsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with action buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        modifyButton = new JButton("Modify");
        cancelButton = new JButton("Cancel Reservation");
        cancelButton.setForeground(Color.RED);

        modifyButton.setEnabled(false);
        cancelButton.setEnabled(false);

        bottomPanel.add(modifyButton);
        bottomPanel.add(cancelButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        refreshButton.addActionListener(e -> loadReservations());

        reservationsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = reservationsTable.getSelectedRow();
                boolean canModify = false;
                if (row >= 0) {
                    String status = (String) tableModel.getValueAt(row, 5);
                    canModify = "ACTIVE".equals(status);
                }
                modifyButton.setEnabled(canModify);
                cancelButton.setEnabled(canModify);
            }
        });

        cancelButton.addActionListener(e -> cancelSelectedReservation());
        modifyButton.addActionListener(e -> modifySelectedReservation());
    }

    public void loadReservations() {
        if (currentUser == null) {
            return;
        }

        refreshButton.setEnabled(false);
        statusLabel.setText("Loading...");
        statusLabel.setForeground(Color.BLUE);

        SwingWorker<List<Reservation>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Reservation> doInBackground() throws Exception {
                return soapClient.getUserReservations(currentUser.getId());
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    currentReservations = get();
                    updateTable();
                    statusLabel.setText(currentReservations.size() + " reservation(s) found");
                    statusLabel.setForeground(Color.BLACK);
                } catch (Exception e) {
                    statusLabel.setText("Error loading reservations");
                    statusLabel.setForeground(Color.RED);
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        for (Reservation res : currentReservations) {
            String timeSlot = "";
            if (res.getStartTime() != null && res.getEndTime() != null) {
                timeSlot = res.getStartTime().toString().substring(0, 5) + " - " +
                        res.getEndTime().toString().substring(0, 5);
            }

            tableModel.addRow(new Object[]{
                    res.getId(),
                    res.getRoomName() != null ? res.getRoomName() : "Room " + res.getRoomId(),
                    res.getReservationDate() != null ? res.getReservationDate().toString() : "",
                    timeSlot,
                    res.getTitle() != null ? res.getTitle() : "",
                    res.getStatus() != null ? res.getStatus().name() : "ACTIVE"
            });
        }
    }

    private Reservation getSelectedReservation() {
        int row = reservationsTable.getSelectedRow();
        if (row >= 0 && row < currentReservations.size()) {
            int id = (Integer) tableModel.getValueAt(row, 0);
            return currentReservations.stream()
                    .filter(r -> r.getId() == id)
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    private void cancelSelectedReservation() {
        Reservation res = getSelectedReservation();
        if (res == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel this reservation?\n\n" +
                        "Room: " + res.getRoomName() + "\n" +
                        "Date: " + res.getReservationDate() + "\n" +
                        "Title: " + res.getTitle(),
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        cancelButton.setEnabled(false);
        statusLabel.setText("Cancelling...");
        statusLabel.setForeground(Color.BLUE);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return soapClient.cancelReservation(res.getId(), currentUser.getId());
            }

            @Override
            protected void done() {
                try {
                    boolean cancelled = get();
                    if (cancelled) {
                        statusLabel.setText("Reservation cancelled successfully");
                        statusLabel.setForeground(new Color(0, 128, 0));
                        loadReservations();
                    } else {
                        statusLabel.setText("Failed to cancel reservation");
                        statusLabel.setForeground(Color.RED);
                    }
                } catch (Exception e) {
                    statusLabel.setText("Error: " + e.getMessage());
                    statusLabel.setForeground(Color.RED);
                }
                cancelButton.setEnabled(true);
            }
        };
        worker.execute();
    }

    private void modifySelectedReservation() {
        Reservation res = getSelectedReservation();
        if (res == null) return;

        // Create modification dialog
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Modify Reservation", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Title:"), gbc);
        JTextField titleField = new JTextField(res.getTitle(), 20);
        gbc.gridx = 1;
        dialog.add(titleField, gbc);

        // Date
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Date:"), gbc);
        JTextField dateField = new JTextField(
                res.getReservationDate() != null ? res.getReservationDate().toString() : "", 12);
        gbc.gridx = 1;
        dialog.add(dateField, gbc);

        // Start time
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Start Time:"), gbc);
        JTextField startField = new JTextField(
                res.getStartTime() != null ? res.getStartTime().toString().substring(0, 5) : "09:00", 8);
        gbc.gridx = 1;
        dialog.add(startField, gbc);

        // End time
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("End Time:"), gbc);
        JTextField endField = new JTextField(
                res.getEndTime() != null ? res.getEndTime().toString().substring(0, 5) : "10:00", 8);
        gbc.gridx = 1;
        dialog.add(endField, gbc);

        // Status label
        JLabel dialogStatus = new JLabel(" ");
        dialogStatus.setForeground(Color.RED);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        dialog.add(dialogStatus, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton saveBtn = new JButton("Save Changes");
        JButton cancelBtn = new JButton("Cancel");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);
        gbc.gridy = 5;
        dialog.add(btnPanel, gbc);

        cancelBtn.addActionListener(e -> dialog.dispose());

        saveBtn.addActionListener(e -> {
            String json = String.format("{\"userId\":%d,\"roomId\":%d,\"title\":\"%s\",\"reservationDate\":\"%s\",\"startTime\":\"%s\",\"endTime\":\"%s\",\"notes\":\"\"}",
                    currentUser.getId(),
                    res.getRoomId(),
                    titleField.getText().replace("\"", "\\\""),
                    dateField.getText(),
                    startField.getText(),
                    endField.getText()
            );

            saveBtn.setEnabled(false);
            dialogStatus.setText("Saving...");
            dialogStatus.setForeground(Color.BLUE);

            SwingWorker<String, Void> worker = new SwingWorker<>() {
                @Override
                protected String doInBackground() throws Exception {
                    return restClient.put("/api/reservations/" + res.getId(), json);
                }

                @Override
                protected void done() {
                    saveBtn.setEnabled(true);
                    try {
                        String response = get();
                        if (response.contains("\"success\":true")) {
                            JOptionPane.showMessageDialog(dialog,
                                    "Reservation updated successfully!",
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
                            dialog.dispose();
                            loadReservations();
                        } else {
                            dialogStatus.setText("Failed to update reservation");
                            dialogStatus.setForeground(Color.RED);
                        }
                    } catch (Exception ex) {
                        dialogStatus.setText("Error: " + ex.getMessage());
                        dialogStatus.setForeground(Color.RED);
                    }
                }
            };
            worker.execute();
        });

        dialog.setVisible(true);
    }

    // Custom cell renderer for status column
    private static class StatusCellRenderer extends JLabel implements TableCellRenderer {
        public StatusCellRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            String status = value != null ? value.toString() : "";
            setText(status);

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(table.getBackground());
                switch (status) {
                    case "ACTIVE":
                        setForeground(new Color(0, 128, 0));
                        break;
                    case "CANCELLED":
                        setForeground(Color.RED);
                        break;
                    case "COMPLETED":
                        setForeground(Color.GRAY);
                        break;
                    default:
                        setForeground(table.getForeground());
                }
            }
            return this;
        }
    }
}
