package com.busbooking.service;

import com.busbooking.model.Booking;
import com.busbooking.dao.BookingDAO;
import com.busbooking.dao.BusDAO;
import com.busbooking.dao.impl.BookingDAOImpl;
import com.busbooking.dao.impl.BusDAOImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingService {
    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);
    private final BookingDAO bookingDAO;
    private final BusDAO busDAO;
    
    public BookingService() {
        this.bookingDAO = new BookingDAOImpl();
        this.busDAO = new BusDAOImpl();
    }
    
    public Long createBooking(Booking booking) throws SQLException {
        logger.debug("Creating new booking for bus {}", booking.getBus().getId());
        Long bookingId = null;
        try {
            bookingId = bookingDAO.create(booking);
            busDAO.updateAvailableSeats(booking.getBus().getId(), -1);
            return bookingId;
        } catch (SQLException e) {
            logger.error("Error creating booking", e);
            if (bookingId != null) {
                try {
                    bookingDAO.delete(bookingId);
                } catch (SQLException cleanupError) {
                    logger.warn("Failed to rollback booking {} after error: {}", bookingId, cleanupError.getMessage());
                }
            }
            throw e;
        }
    }
    
    public List<Integer> getBookedSeats(Long busId) {
        try {
            return bookingDAO.getBookedSeats(busId);
        } catch (SQLException e) {
            logger.error("Error getting booked seats for bus {}", busId, e);
            return new ArrayList<>();
        }
    }
    
    public List<Booking> getUserBookings(Long userId) {
        try {
            return bookingDAO.findByUserId(userId);
        } catch (SQLException e) {
            logger.error("Error getting bookings for user {}", userId, e);
            return new ArrayList<>();
        }
    }
    
    public List<Booking> getAllBookings() {
        try {
            return bookingDAO.findAll();
        } catch (SQLException e) {
            logger.error("Error getting all bookings", e);
            return new ArrayList<>();
        }
    }

    public Booking getBookingById(Long bookingId) {
        try {
            Optional<Booking> booking = bookingDAO.findById(bookingId);
            return booking.orElse(null);
        } catch (SQLException e) {
            logger.error("Error loading booking {}", bookingId, e);
            return null;
        }
    }

    public boolean cancelBooking(Long bookingId) {
        try {
            Optional<Booking> bookingOpt = bookingDAO.findById(bookingId);
            if (bookingOpt.isEmpty()) {
                return false;
            }

            Booking booking = bookingOpt.get();
            if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
                logger.debug("Booking {} already cancelled", bookingId);
                return false;
            }

            String previousStatus = booking.getStatus();
            boolean cancelled = bookingDAO.cancel(bookingId);
            if (cancelled) {
                try {
                    busDAO.updateAvailableSeats(booking.getBus().getId(), 1);
                } catch (SQLException seatUpdateError) {
                    logger.error("Failed to restore seats after cancelling booking {}", bookingId, seatUpdateError);
                    // Best-effort rollback of booking status
                    booking.setStatus(previousStatus);
                    try {
                        bookingDAO.update(booking);
                    } catch (SQLException rollbackError) {
                        logger.warn("Failed to restore booking {} status after seat update failure: {}", bookingId, rollbackError.getMessage());
                    }
                    return false;
                }
            }
            return cancelled;
        } catch (SQLException e) {
            logger.error("Error canceling booking {}", bookingId, e);
            return false;
        }
    }
}