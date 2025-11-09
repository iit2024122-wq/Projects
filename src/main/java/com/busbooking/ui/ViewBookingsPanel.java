package com.busbooking.ui;

import com.busbooking.model.Booking;
import com.busbooking.model.Bus;
import com.busbooking.model.User;
import com.busbooking.service.BookingService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ViewBookingsPanel extends JPanel {
    private final User currentUser;
    private final BookingService bookingService;
    private final JTable bookingTable;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    public ViewBookingsPanel(User user) {
        this.currentUser = user;
        this.bookingService = new BookingService();
        
        setLayout(new BorderLayout());
        
        // Create table model
        String[] columns = {"Booking ID", "Bus Number", "Source", "Destination",
                          "Departure", "Seat Number", "Total Fare", "Status", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8; // Only action column is editable
            }
        };
        
        // Create table
        bookingTable = new JTable(model);
        bookingTable.getColumnModel().getColumn(8).setCellRenderer(new ButtonRenderer());
        bookingTable.getColumnModel().getColumn(8).setCellEditor(new ButtonEditor(new JTextField()));
        
        // Set column widths
        bookingTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        bookingTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        bookingTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        bookingTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        bookingTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        bookingTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        bookingTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        bookingTable.getColumnModel().getColumn(7).setPreferredWidth(100);
        bookingTable.getColumnModel().getColumn(8).setPreferredWidth(100);
        
        // Add scroll pane
        JScrollPane scrollPane = new JScrollPane(bookingTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Add refresh button
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadBookings());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Load bookings
        loadBookings();
    }
    
    private void loadBookings() {
        DefaultTableModel model = (DefaultTableModel) bookingTable.getModel();
        model.setRowCount(0); // Clear existing rows
        
        List<Booking> bookings = currentUser.isAdmin()
            ? bookingService.getAllBookings()
            : bookingService.getUserBookings(currentUser.getId());
        for (Booking booking : bookings) {
            Bus bus = booking.getBus();
            String departure = (bus != null && bus.getDepartureTime() != null)
                ? bus.getDepartureTime().format(dateFormatter)
                : "-";
            String status = booking.getStatus() != null ? booking.getStatus() : "-";

            model.addRow(new Object[]{
                booking.getId(),
                bus != null ? bus.getBusNumber() : "-",
                bus != null ? bus.getSource() : "-",
                bus != null ? bus.getDestination() : "-",
                departure,
                booking.getSeatNumber(),
                booking.getTotalFare() != null
                    ? String.format("₹%.2f", booking.getTotalFare())
                    : "-",
                status,
                "CONFIRMED".equalsIgnoreCase(status) ? "Cancel" : "-"
            });
        }
    }

    public void refreshBookings() {
        loadBookings();
    }
    
    // Custom button renderer
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            setEnabled(!"CANCELLED".equals(table.getValueAt(row, 7)));
            return this;
        }
    }
    
    // Custom button editor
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
                // Handle cancel booking
                int row = bookingTable.getSelectedRow();
                if (row != -1) {
                    Long bookingId = (Long) bookingTable.getValueAt(row, 0);
                    handleCancelBooking(bookingId);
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
    
    private void handleCancelBooking(Long bookingId) {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to cancel this booking?",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            try {
                if (bookingService.cancelBooking(bookingId)) {
                    JOptionPane.showMessageDialog(this,
                        "Booking cancelled successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadBookings(); // Refresh the table
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Failed to cancel booking",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error cancelling booking: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}