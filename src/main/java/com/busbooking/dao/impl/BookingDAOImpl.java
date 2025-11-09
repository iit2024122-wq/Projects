package com.busbooking.dao.impl;

import com.busbooking.dao.BookingDAO;
import com.busbooking.dao.util.JdbcUtils;
import com.busbooking.db.DatabaseConnection;
import com.busbooking.model.Booking;
import com.busbooking.model.Bus;
import com.busbooking.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingDAOImpl implements BookingDAO {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final String BASE_SELECT = """
        SELECT
            b.id             AS booking_id,
            b.user_id        AS booking_user_id,
            b.bus_id         AS booking_bus_id,
            b.seat_number    AS booking_seat_number,
            b.booking_time   AS booking_time,
            b.total_fare     AS booking_total_fare,
            b.status         AS booking_status,
            b.payment_id     AS booking_payment_id,
            b.comments       AS booking_comments,
            u.id             AS user_id,
            u.username       AS user_username,
            u.password       AS user_password,
            u.email          AS user_email,
            u.full_name      AS user_full_name,
            u.phone_number   AS user_phone,
            u.is_admin       AS user_is_admin,
            bus.id           AS bus_id,
            bus.bus_number   AS bus_number,
            bus.source       AS bus_source,
            bus.destination  AS bus_destination,
            bus.departure_time AS bus_departure_time,
            bus.arrival_time   AS bus_arrival_time,
            bus.total_seats     AS bus_total_seats,
            bus.available_seats AS bus_available_seats,
            bus.fare             AS bus_fare,
            bus.bus_type         AS bus_type
        FROM bookings b
        JOIN users u ON b.user_id = u.id
        JOIN buses bus ON b.bus_id = bus.id
        """;

    private final DatabaseConnection dbConnection;

    public BookingDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    @Override
    public Long create(Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings (user_id, bus_id, seat_number, booking_time, booking_date, " +
                    "total_fare, status, payment_id, comments) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, booking.getUser().getId());
            stmt.setLong(2, booking.getBus().getId());
            stmt.setInt(3, booking.getSeatNumber());
            String dt = formatDateTime(booking.getBookingTime());
            stmt.setString(4, dt);
            stmt.setString(5, dt);
            stmt.setBigDecimal(6, booking.getTotalFare());
            stmt.setString(7, booking.getStatus());
            stmt.setString(8, booking.getPaymentId());
            stmt.setString(9, booking.getComments());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating booking failed, no rows affected.");
            }
            
            Long id = JdbcUtils.extractGeneratedId(stmt, conn);
            booking.setId(id);
            return id;
        }
    }

    @Override
    public Optional<Booking> findById(Long id) throws SQLException {
        String sql = BASE_SELECT + " WHERE b.id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToBooking(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Booking> findByUserId(Long userId) throws SQLException {
        String sql = BASE_SELECT + " WHERE b.user_id = ? ORDER BY datetime(b.booking_time) DESC";
        
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        return bookings;
    }

    @Override
    public List<Booking> findByBusId(Long busId) throws SQLException {
        String sql = BASE_SELECT + " WHERE b.bus_id = ?";
        
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, busId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        return bookings;
    }

    @Override
    public List<Booking> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY datetime(b.booking_time) DESC";
        List<Booking> bookings = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        }
        return bookings;
    }

    @Override
    public List<Integer> getBookedSeats(Long busId) throws SQLException {
    String sql = "SELECT DISTINCT seat_number FROM bookings WHERE bus_id = ? AND status != 'CANCELLED'";
        List<Integer> bookedSeats = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, busId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookedSeats.add(rs.getInt("seat_number"));
                }
            }
        }
        return bookedSeats;
    }

    @Override
    public void update(Booking booking) throws SQLException {
        String sql = "UPDATE bookings SET user_id = ?, bus_id = ?, seat_number = ?, " +
                    "booking_time = ?, booking_date = ?, total_fare = ?, status = ?, payment_id = ?, comments = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, booking.getUser().getId());
            stmt.setLong(2, booking.getBus().getId());
            stmt.setInt(3, booking.getSeatNumber());
            String dt = formatDateTime(booking.getBookingTime());
            stmt.setString(4, dt);
            stmt.setString(5, dt);
            stmt.setBigDecimal(6, booking.getTotalFare());
            stmt.setString(7, booking.getStatus());
            stmt.setString(8, booking.getPaymentId());
            stmt.setString(9, booking.getComments());
            stmt.setLong(10, booking.getId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating booking failed, no rows affected.");
            }
        }
    }

    @Override
    public boolean cancel(Long bookingId) throws SQLException {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, bookingId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM bookings WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Deleting booking failed, no rows affected.");
            }
        }
    }

    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setId(rs.getLong("booking_id"));

        User user = new User();
        user.setId(rs.getLong("user_id"));
        user.setUsername(rs.getString("user_username"));
        user.setPassword(rs.getString("user_password"));
        user.setEmail(rs.getString("user_email"));
        user.setFullName(rs.getString("user_full_name"));
        user.setPhoneNumber(rs.getString("user_phone"));
        user.setAdmin(rs.getInt("user_is_admin") == 1);
        booking.setUser(user);

        Bus bus = new Bus();
        bus.setId(rs.getLong("bus_id"));
        bus.setBusNumber(rs.getString("bus_number"));
        bus.setSource(rs.getString("bus_source"));
        bus.setDestination(rs.getString("bus_destination"));
        bus.setDepartureTime(parseDateTime(rs.getString("bus_departure_time")));
        bus.setArrivalTime(parseDateTime(rs.getString("bus_arrival_time")));
        bus.setTotalSeats(rs.getInt("bus_total_seats"));
        bus.setAvailableSeats(rs.getInt("bus_available_seats"));
        bus.setFare(rs.getBigDecimal("bus_fare"));
        bus.setBusType(rs.getString("bus_type"));
        booking.setBus(bus);

        booking.setBookingTime(parseDateTime(rs.getString("booking_time")));
        booking.setSeatNumber(rs.getInt("booking_seat_number"));
        booking.setTotalFare(rs.getBigDecimal("booking_total_fare"));
        booking.setStatus(rs.getString("booking_status"));
        booking.setPaymentId(rs.getString("booking_payment_id"));
        booking.setComments(rs.getString("booking_comments"));

        return booking;
    }

    private String formatDateTime(LocalDateTime value) {
        return value != null ? DATE_TIME_FORMATTER.format(value) : null;
    }

    private LocalDateTime parseDateTime(String value) {
        return value != null && !value.isBlank() ? LocalDateTime.parse(value, DATE_TIME_FORMATTER) : null;
    }
}