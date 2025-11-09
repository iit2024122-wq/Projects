package com.busbooking.ui;

import com.busbooking.model.Bus;
import com.busbooking.model.User;
import com.busbooking.service.BusService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AvailableBusesPanel extends JPanel {
    private final JTable busTable;
    private final BusService busService;
    private final User currentUser;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    public AvailableBusesPanel(User user) {
        busService = new BusService();
        this.currentUser = user;
        setLayout(new BorderLayout());
        
        String[] columns = {"Bus Number", "Source", "Destination", "Departure Time", "Available Seats", "Fare", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };
        
        busTable = new JTable(model);
        busTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        busTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JTextField()));
        
        busTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        busTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        busTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        busTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        busTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        busTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        busTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        JScrollPane scrollPane = new JScrollPane(busTable);
        add(scrollPane, BorderLayout.CENTER);
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchBuses(searchField.getText()));
        
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        
        add(searchPanel, BorderLayout.NORTH);
        loadBuses();
    }
    
    private void loadBuses() {
        DefaultTableModel model = (DefaultTableModel) busTable.getModel();
        model.setRowCount(0); // Clear existing rows
        
        List<Bus> buses = busService.getAllAvailableBuses();
        for (Bus bus : buses) {
            model.addRow(new Object[]{
                bus.getBusNumber(),
                bus.getSource(),
                bus.getDestination(),
                bus.getDepartureTime() != null ? bus.getDepartureTime().format(dateFormatter) : "-",
                bus.getAvailableSeats(),
                String.format("₹%.2f", bus.getFare()),
                "Book"
            });
        }
    }
    
    private void searchBuses(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            loadBuses();
            return;
        }
        DefaultTableModel model = (DefaultTableModel) busTable.getModel();
        model.setRowCount(0); // Clear existing rows
        
        List<Bus> buses = busService.searchBuses(keyword);
        for (Bus bus : buses) {
            model.addRow(new Object[]{
                bus.getBusNumber(),
                bus.getSource(),
                bus.getDestination(),
                bus.getDepartureTime() != null ? bus.getDepartureTime().format(dateFormatter) : "-",
                bus.getAvailableSeats(),
                String.format("₹%.2f", bus.getFare()),
                "Book"
            });
        }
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
                // Handle booking
                int row = busTable.getSelectedRow();
                if (row != -1) {
                    String busNumber = busTable.getValueAt(row, 0).toString();
                    showBookingDialog(busNumber);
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
    
    private void showBookingDialog(String busNumber) {
        Bus bus = busService.getBusByNumber(busNumber);
        if (bus != null && currentUser != null) {
            BookingDialog dialog = new BookingDialog(
                SwingUtilities.getWindowAncestor(this),
                bus,
                currentUser
            );
            dialog.setVisible(true);
            loadBuses();
        }
    }
}