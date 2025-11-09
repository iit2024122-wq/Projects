package com.busbooking.dao.impl;

import com.busbooking.dao.BusDAO;
import com.busbooking.dao.util.JdbcUtils;
import com.busbooking.db.DatabaseConnection;
import com.busbooking.model.Bus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BusDAOImpl implements BusDAO {
    private static final Logger logger = LoggerFactory.getLogger(BusDAOImpl.class);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private final DatabaseConnection dbConnection;

    public BusDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    @Override
    public Long create(Bus bus) throws SQLException {
        logger.debug("Creating bus record for {}", bus.getBusNumber());
        String sql = "INSERT INTO buses (bus_number, source, destination, departure_time, " +
                    "arrival_time, total_seats, available_seats, fare, bus_type) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, bus.getBusNumber());
            stmt.setString(2, bus.getSource());
            stmt.setString(3, bus.getDestination());
            stmt.setString(4, formatDateTime(bus.getDepartureTime()));
            stmt.setString(5, formatDateTime(bus.getArrivalTime()));
            stmt.setInt(6, bus.getTotalSeats());
            int availableSeats = bus.getAvailableSeats() > 0 ? bus.getAvailableSeats() : bus.getTotalSeats();
            stmt.setInt(7, availableSeats);
            stmt.setBigDecimal(8, bus.getFare());
            stmt.setString(9, bus.getBusType());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating bus failed, no rows affected.");
            }
            
            Long id = JdbcUtils.extractGeneratedId(stmt, conn);
            bus.setAvailableSeats(availableSeats);
            return id;
        }
    }

    @Override
    public Optional<Bus> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM buses WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToBus(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public Optional<Bus> findByBusNumber(String busNumber) throws SQLException {
        String sql = "SELECT * FROM buses WHERE bus_number = ?";
    logger.debug("Fetching bus by number: {}", busNumber);
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, busNumber);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToBus(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Bus> findAll() throws SQLException {
        String sql = "SELECT * FROM buses";
    logger.trace("Fetching all buses from database");
        List<Bus> buses = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                buses.add(mapResultSetToBus(rs));
            }
        }
        return buses;
    }

    @Override
    public List<Bus> findAllAvailable() throws SQLException {
        String sql = "SELECT * FROM buses WHERE available_seats > 0 ORDER BY datetime(departure_time)";
    logger.trace("Fetching all available buses");
        List<Bus> buses = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                buses.add(mapResultSetToBus(rs));
            }
        }
        return buses;
    }

    @Override
    public List<Bus> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM buses WHERE bus_number LIKE ? OR source LIKE ? OR destination LIKE ?";
    logger.debug("Searching buses with keyword: {}", keyword);
        List<Bus> buses = new ArrayList<>();
        String searchPattern = "%" + keyword + "%";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    buses.add(mapResultSetToBus(rs));
                }
            }
        }
        return buses;
    }

    @Override
    public List<Bus> findAvailableByRoute(String source, String destination) throws SQLException {
        StringBuilder sqlBuilder = new StringBuilder(
            "SELECT * FROM buses WHERE available_seats > 0"
        );
        logger.debug("Searching available buses by route. source={}, destination={}", source, destination);

        boolean hasSource = source != null && !source.isBlank();
        boolean hasDestination = destination != null && !destination.isBlank();

        if (hasSource) {
            sqlBuilder.append(" AND LOWER(source) LIKE ?");
        }
        if (hasDestination) {
            sqlBuilder.append(" AND LOWER(destination) LIKE ?");
        }
        sqlBuilder.append(" ORDER BY datetime(departure_time)");

        List<Bus> buses = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {

            int index = 1;
            if (hasSource) {
                stmt.setString(index++, "%" + source.toLowerCase() + "%");
            }
            if (hasDestination) {
                stmt.setString(index, "%" + destination.toLowerCase() + "%");
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    buses.add(mapResultSetToBus(rs));
                }
            }
        }
        return buses;
    }

    @Override
    public void update(Bus bus) throws SQLException {
        String sql = "UPDATE buses SET bus_number = ?, source = ?, destination = ?, " +
                    "departure_time = ?, arrival_time = ?, total_seats = ?, available_seats = ?, fare = ?, bus_type = ? " +
                    "WHERE id = ?";
    logger.debug("Updating bus {}", bus.getId());
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, bus.getBusNumber());
            stmt.setString(2, bus.getSource());
            stmt.setString(3, bus.getDestination());
            stmt.setString(4, formatDateTime(bus.getDepartureTime()));
            stmt.setString(5, formatDateTime(bus.getArrivalTime()));
            stmt.setInt(6, bus.getTotalSeats());
            stmt.setInt(7, bus.getAvailableSeats());
            stmt.setBigDecimal(8, bus.getFare());
            stmt.setString(9, bus.getBusType());
            stmt.setLong(10, bus.getId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating bus failed, no rows affected.");
            }
        }
    }

    @Override
    public void updateAvailableSeats(Long busId, int seatCount) throws SQLException {
    String sql = "UPDATE buses SET available_seats = MIN(total_seats, MAX(0, available_seats + ?)) WHERE id = ?";
    logger.debug("Adjusting available seats for bus {} by {}", busId, seatCount);
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, seatCount);
            stmt.setLong(2, busId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating available seats failed, no rows affected.");
            }
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM buses WHERE id = ?";
    logger.debug("Deleting bus {}", id);
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Deleting bus failed, no rows affected.");
            }
        }
    }

    private Bus mapResultSetToBus(ResultSet rs) throws SQLException {
        Bus bus = new Bus();
        bus.setId(rs.getLong("id"));
        bus.setBusNumber(rs.getString("bus_number"));
        bus.setSource(rs.getString("source"));
        bus.setDestination(rs.getString("destination"));
        bus.setDepartureTime(parseDateTime(rs.getString("departure_time")));
        bus.setArrivalTime(parseDateTime(rs.getString("arrival_time")));
        bus.setTotalSeats(rs.getInt("total_seats"));
        bus.setAvailableSeats(rs.getInt("available_seats"));
        bus.setFare(rs.getBigDecimal("fare"));
        bus.setBusType(rs.getString("bus_type"));
        return bus;
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? DATE_TIME_FORMATTER.format(dateTime) : null;
    }

    private LocalDateTime parseDateTime(String value) {
        return value != null && !value.isBlank() ? LocalDateTime.parse(value, DATE_TIME_FORMATTER) : null;
    }
}