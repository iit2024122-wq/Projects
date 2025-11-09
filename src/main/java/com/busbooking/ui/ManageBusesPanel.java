package com.busbooking.ui;

import com.busbooking.model.Bus;
import com.busbooking.service.BusService;
import com.busbooking.ui.components.SwingHelper;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ManageBusesPanel extends JPanel {
    private final BusService busService;
    private final JTable busTable;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ManageBusesPanel() {
        this.busService = new BusService();
        setLayout(new BorderLayout());
        
        // Create table model
        String[] columns = {"Bus ID", "Bus Number", "Source", "Destination", "Departure Time",
                         "Total Seats", "Available Seats", "Fare", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8; // Only action column is editable
            }
        };
        
        // Create table
        busTable = new JTable(model);
        busTable.getColumnModel().getColumn(8).setCellRenderer(new ButtonRenderer());
        busTable.getColumnModel().getColumn(8).setCellEditor(new ButtonEditor(new JTextField()));
        
        // Add scroll pane
        JScrollPane scrollPane = new JScrollPane(busTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Add buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBusButton = new JButton("Add New Bus");
        JButton refreshButton = new JButton("Refresh");
        
        addBusButton.addActionListener(e -> showAddBusDialog());
        refreshButton.addActionListener(e -> loadBuses());
        
        buttonPanel.add(addBusButton);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Load buses
        loadBuses();
    }
    
    private void loadBuses() {
        DefaultTableModel model = (DefaultTableModel) busTable.getModel();
        model.setRowCount(0);
        
        List<Bus> buses = busService.getAllBuses();
        for (Bus bus : buses) {
            model.addRow(new Object[]{
                bus.getId(),
                bus.getBusNumber(),
                bus.getSource(),
                bus.getDestination(),
                bus.getDepartureTime().format(dateFormatter),
                bus.getTotalSeats(),
                bus.getAvailableSeats(),
                String.format("₹%.2f", bus.getFare()),
                "Edit"
            });
        }
    }
    
    private void showAddBusDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Add New Bus", true);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = SwingHelper.createFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField busNumberField = new JTextField(20);
        JTextField sourceField = new JTextField(20);
        JTextField destinationField = new JTextField(20);
        JTextField departureField = new JTextField(20);
        JTextField arrivalField = new JTextField(20);
        JTextField totalSeatsField = new JTextField(20);
        JTextField availableSeatsField = new JTextField(20);
        JTextField fareField = new JTextField(20);
        JTextField busTypeField = new JTextField(20);

        SwingHelper.addFormField(formPanel, "Bus Number:", busNumberField, gbc, 0);
        SwingHelper.addFormField(formPanel, "Source:", sourceField, gbc, 1);
        SwingHelper.addFormField(formPanel, "Destination:", destinationField, gbc, 2);
        SwingHelper.addFormField(formPanel, "Departure (yyyy-MM-dd HH:mm):", departureField, gbc, 3);
        SwingHelper.addFormField(formPanel, "Arrival (optional):", arrivalField, gbc, 4);
        SwingHelper.addFormField(formPanel, "Total Seats:", totalSeatsField, gbc, 5);
        SwingHelper.addFormField(formPanel, "Available Seats:", availableSeatsField, gbc, 6);
        SwingHelper.addFormField(formPanel, "Fare:", fareField, gbc, 7);
        SwingHelper.addFormField(formPanel, "Bus Type:", busTypeField, gbc, 8);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = SwingHelper.createButtonPanel();
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> {
            try {
                Bus bus = new Bus();
                bus.setBusNumber(busNumberField.getText().trim());
                bus.setSource(sourceField.getText().trim());
                bus.setDestination(destinationField.getText().trim());
                bus.setDepartureTime(parseDateTime(departureField.getText().trim()));
                bus.setArrivalTime(parseOptionalDateTime(arrivalField.getText().trim()));
                int totalSeats = Integer.parseInt(totalSeatsField.getText().trim());
                bus.setTotalSeats(totalSeats);
                String availableText = availableSeatsField.getText().trim();
                int availableSeats = availableText.isEmpty() ? totalSeats : Integer.parseInt(availableText);
                bus.setAvailableSeats(Math.min(availableSeats, totalSeats));
                bus.setFare(new BigDecimal(fareField.getText().trim()));
                bus.setBusType(busTypeField.getText().trim());

                if (busService.addBus(bus)) {
                    SwingHelper.showSuccess(dialog, "Bus added successfully");
                    dialog.dispose();
                    loadBuses();
                } else {
                    SwingHelper.showError(dialog, "Failed to add bus. Please verify the details.");
                }
            } catch (Exception ex) {
                SwingHelper.showError(dialog, "Error saving bus: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    // Button renderer
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }
    
    // Button editor
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        
        public ButtonEditor(JTextField textField) {
            super(textField);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                // Handle edit action
                int row = busTable.getSelectedRow();
                if (row != -1) {
                    Long busId = (Long) busTable.getValueAt(row, 0);
                    showEditBusDialog(busId);
                }
            }
            isPushed = false;
            return label;
        }
        
        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
    
    private void showEditBusDialog(Long busId) {
        Bus bus = busService.getBusById(busId);
        if (bus == null) {
            JOptionPane.showMessageDialog(this,
                "Bus not found!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Edit Bus", true);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = SwingHelper.createFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField busNumberField = new JTextField(bus.getBusNumber(), 20);
        JTextField sourceField = new JTextField(bus.getSource(), 20);
        JTextField destinationField = new JTextField(bus.getDestination(), 20);
        JTextField departureField = new JTextField(formatDateTime(bus.getDepartureTime()), 20);
        JTextField arrivalField = new JTextField(formatDateTime(bus.getArrivalTime()), 20);
        JTextField totalSeatsField = new JTextField(String.valueOf(bus.getTotalSeats()), 20);
        JTextField availableSeatsField = new JTextField(String.valueOf(bus.getAvailableSeats()), 20);
        JTextField fareField = new JTextField(bus.getFare().toPlainString(), 20);
        JTextField busTypeField = new JTextField(bus.getBusType() != null ? bus.getBusType() : "", 20);

        SwingHelper.addFormField(formPanel, "Bus Number:", busNumberField, gbc, 0);
        SwingHelper.addFormField(formPanel, "Source:", sourceField, gbc, 1);
        SwingHelper.addFormField(formPanel, "Destination:", destinationField, gbc, 2);
        SwingHelper.addFormField(formPanel, "Departure (yyyy-MM-dd HH:mm):", departureField, gbc, 3);
        SwingHelper.addFormField(formPanel, "Arrival (optional):", arrivalField, gbc, 4);
        SwingHelper.addFormField(formPanel, "Total Seats:", totalSeatsField, gbc, 5);
        SwingHelper.addFormField(formPanel, "Available Seats:", availableSeatsField, gbc, 6);
        SwingHelper.addFormField(formPanel, "Fare:", fareField, gbc, 7);
        SwingHelper.addFormField(formPanel, "Bus Type:", busTypeField, gbc, 8);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = SwingHelper.createButtonPanel();
        JButton saveButton = new JButton("Save");
        JButton deleteButton = new JButton("Delete");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> {
            try {
                bus.setBusNumber(busNumberField.getText().trim());
                bus.setSource(sourceField.getText().trim());
                bus.setDestination(destinationField.getText().trim());
                bus.setDepartureTime(parseDateTime(departureField.getText().trim()));
                bus.setArrivalTime(parseOptionalDateTime(arrivalField.getText().trim()));
                int totalSeats = Integer.parseInt(totalSeatsField.getText().trim());
                bus.setTotalSeats(totalSeats);
                int availableSeats = Integer.parseInt(availableSeatsField.getText().trim());
                bus.setAvailableSeats(Math.min(availableSeats, totalSeats));
                bus.setFare(new BigDecimal(fareField.getText().trim()));
                bus.setBusType(busTypeField.getText().trim());

                if (busService.updateBus(bus)) {
                    SwingHelper.showSuccess(dialog, "Bus updated successfully");
                    dialog.dispose();
                    loadBuses();
                } else {
                    SwingHelper.showError(dialog, "Failed to update bus");
                }
            } catch (Exception ex) {
                SwingHelper.showError(dialog, "Error updating bus: " + ex.getMessage());
            }
        });

        deleteButton.addActionListener(e -> {
            if (SwingHelper.showConfirmation(dialog, "Are you sure you want to delete this bus?")) {
                if (busService.deleteBus(bus.getId())) {
                    SwingHelper.showSuccess(dialog, "Bus deleted");
                    dialog.dispose();
                    loadBuses();
                } else {
                    SwingHelper.showError(dialog, "Failed to delete bus");
                }
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Date and time is required");
        }
        return LocalDateTime.parse(value, dateFormatter);
    }

    private LocalDateTime parseOptionalDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(value, dateFormatter);
    }

    private String formatDateTime(LocalDateTime value) {
        return value != null ? value.format(dateFormatter) : "";
    }
}