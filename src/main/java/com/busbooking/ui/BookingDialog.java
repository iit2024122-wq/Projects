package com.busbooking.ui;

import com.busbooking.model.Bus;
import com.busbooking.model.User;
import com.busbooking.model.Booking;
import com.busbooking.service.BookingService;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookingDialog extends JDialog {
    private final Bus bus;
    private final User currentUser;
    private final BookingService bookingService;
    private final List<JToggleButton> seatButtons;
    private JButton bookButton;
    private boolean bookingCompleted;
    
    public BookingDialog(Window owner, Bus bus, User user) {
        super(owner, "Book Seats - " + bus.getBusNumber(), ModalityType.APPLICATION_MODAL);
        this.bus = bus;
        this.currentUser = user;
        this.bookingService = new BookingService();
    this.seatButtons = new ArrayList<>();
    this.bookingCompleted = false;
        
        initComponents();
        loadBookedSeats();
        
        pack();
        setLocationRelativeTo(owner);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        infoPanel.add(new JLabel("Bus Number:"));
        infoPanel.add(new JLabel(bus.getBusNumber()));
        
        infoPanel.add(new JLabel("From:"));
        infoPanel.add(new JLabel(bus.getSource()));
        
        infoPanel.add(new JLabel("To:"));
        infoPanel.add(new JLabel(bus.getDestination()));
        
        infoPanel.add(new JLabel("Departure:"));
        infoPanel.add(new JLabel(bus.getDepartureTime().toString()));
        
        add(infoPanel, BorderLayout.NORTH);
        
        JPanel seatsPanel = new JPanel(new GridLayout(0, 5, 5, 5));
        seatsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        int totalSeats = Math.max(1, bus.getTotalSeats());
        for (int i = 1; i <= totalSeats; i++) {
            JToggleButton seatButton = new JToggleButton("Seat " + i);
            seatButton.setPreferredSize(new Dimension(80, 40));
            seatButtons.add(seatButton);
            seatsPanel.add(seatButton);
        }
        
        add(new JScrollPane(seatsPanel), BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bookButton = new JButton("Book Selected Seats");
        bookButton.addActionListener(e -> bookSeats());

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(bookButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadBookedSeats() {
        try {
            for (JToggleButton button : seatButtons) {
                button.setEnabled(true);
                button.setBackground(null);
                button.setSelected(false);
            }

            List<Integer> bookedSeats = bookingService.getBookedSeats(bus.getId());
            for (int seatNumber : bookedSeats) {
                if (seatNumber <= seatButtons.size()) {
                    JToggleButton button = seatButtons.get(seatNumber - 1);
                    button.setEnabled(false);
                    button.setBackground(Color.RED);
                    button.setSelected(false);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error loading booked seats: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void bookSeats() {
        List<Integer> selectedSeats = new ArrayList<>();
        for (int i = 0; i < seatButtons.size(); i++) {
            if (seatButtons.get(i).isSelected()) {
                selectedSeats.add(i + 1);
            }
        }
        
        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please select at least one seat to book.",
                "No Seats Selected",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Calculate total fare
        BigDecimal totalFare = bus.getFare().multiply(BigDecimal.valueOf(selectedSeats.size()));
        
        // Show confirmation dialog
        int choice = JOptionPane.showConfirmDialog(
            this,
            String.format("Total fare for %d seat(s): ₹%.2f\nProceed with booking?",
                selectedSeats.size(), totalFare),
            "Confirm Booking",
            JOptionPane.YES_NO_OPTION
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            List<Integer> seatsToBook = new ArrayList<>(selectedSeats);
            setWorkingState(true);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    for (int seatNumber : seatsToBook) {
                        Booking booking = new Booking();
                        booking.setUser(currentUser);
                        booking.setBus(bus);
                        booking.setBookingTime(LocalDateTime.now());
                        booking.setSeatNumber(seatNumber);
                        booking.setTotalFare(bus.getFare());
                        booking.setStatus("CONFIRMED");
                        bookingService.createBooking(booking);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();

                        for (int seatNumber : seatsToBook) {
                            if (seatNumber <= seatButtons.size()) {
                                JToggleButton button = seatButtons.get(seatNumber - 1);
                                button.setEnabled(false);
                                button.setBackground(Color.RED);
                                button.setSelected(false);
                            }
                        }
                        bus.setAvailableSeats(Math.max(0, bus.getAvailableSeats() - seatsToBook.size()));

                        bookingCompleted = true;
                        setWorkingState(false);

                        JOptionPane.showMessageDialog(BookingDialog.this,
                            "Booking successful!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } catch (Exception e) {
                        setWorkingState(false);
                        JOptionPane.showMessageDialog(BookingDialog.this,
                            "Error creating booking: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    public boolean isBookingCompleted() {
        return bookingCompleted;
    }

    private void setWorkingState(boolean working) {
        setCursor(working
            ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
            : Cursor.getDefaultCursor());
        if (bookButton != null) {
            bookButton.setEnabled(!working);
        }
    }
}