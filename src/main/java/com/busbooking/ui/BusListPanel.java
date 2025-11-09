package com.busbooking.ui;

import com.busbooking.model.Bus;
import com.busbooking.model.User;
import com.busbooking.service.BusService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BusListPanel extends JPanel {
    private final User currentUser;
    private final BusService busService;
    private final JTable busTable;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private String lastSourceFilter = "";
    private String lastDestinationFilter = "";
    private JTextField sourceField;
    private JTextField destField;
    private final Runnable bookingCompleteCallback;
    
    public BusListPanel(User user) {
        this(user, null);
    }

    public BusListPanel(User user, Runnable bookingCompleteCallback) {
        this.currentUser = user;
        this.busService = new BusService();
        this.bookingCompleteCallback = bookingCompleteCallback;
        
        setLayout(new BorderLayout());
        
        // Create table model
        String[] columns = {"Bus Number", "Source", "Destination", "Departure Time",
                          "Available Seats", "Fare", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // Only action column is editable
            }
        };
        
        // Create table
        busTable = new JTable(model);
        busTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        busTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JTextField()));
        
        // Set column widths
        busTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        busTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        busTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        busTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        busTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        busTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        busTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        
        // Add scroll pane
        JScrollPane scrollPane = new JScrollPane(busTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // Add search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search"));
        
        searchPanel.add(new JLabel("Source:"));
        sourceField = new JTextField(15);
        searchPanel.add(sourceField);
        
        searchPanel.add(new JLabel("Destination:"));
        destField = new JTextField(15);
        searchPanel.add(destField);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> {
            lastSourceFilter = sourceField.getText().trim();
            lastDestinationFilter = destField.getText().trim();
            loadBuses(lastSourceFilter, lastDestinationFilter);
        });
        searchPanel.add(searchButton);
        
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> {
            sourceField.setText("");
            destField.setText("");
            lastSourceFilter = "";
            lastDestinationFilter = "";
            loadBuses("", "");
        });
        searchPanel.add(resetButton);
        
        add(searchPanel, BorderLayout.NORTH);
        
        // Load all buses initially
        loadBuses("", "");
    }
    
    private void loadBuses(String source, String destination) {
        DefaultTableModel model = (DefaultTableModel) busTable.getModel();
        model.setRowCount(0); // Clear existing rows

        List<Bus> buses;
        boolean noFilters = source == null || source.isBlank();
        noFilters = noFilters && (destination == null || destination.isBlank());
        if (noFilters) {
            buses = busService.getAllAvailableBuses();
        } else {
            buses = busService.searchBuses(source, destination);
        }

        for (Bus bus : buses) {
            String departure = bus.getDepartureTime() != null
                ? bus.getDepartureTime().format(dateFormatter)
                : "-";
            model.addRow(new Object[]{
                bus.getBusNumber(),
                bus.getSource(),
                bus.getDestination(),
                departure,
                bus.getAvailableSeats(),
                String.format("₹%.2f", bus.getFare()),
                "Book"
            });
        }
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
                // Get bus information and show booking dialog
                int row = busTable.getSelectedRow();
                if (row != -1) {
                    String busNumber = (String) busTable.getValueAt(row, 0);
                    Bus bus = busService.getBusByNumber(busNumber);
                    if (bus != null) {
                        showBookingDialog(bus);
                    }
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
    
    private void showBookingDialog(Bus bus) {
        if (bus.getAvailableSeats() <= 0) {
            JOptionPane.showMessageDialog(this,
                "Sorry, no seats available for this bus.",
                "No Seats Available",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        BookingDialog dialog = new BookingDialog(SwingUtilities.getWindowAncestor(this),
                                               bus, currentUser);
        dialog.setVisible(true);

        // Reload buses after booking to refresh availability
        loadBuses(lastSourceFilter, lastDestinationFilter);

        if (bookingCompleteCallback != null && dialog.isBookingCompleted()) {
            bookingCompleteCallback.run();
        }
    }
}