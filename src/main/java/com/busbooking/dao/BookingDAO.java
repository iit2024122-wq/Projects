package com.busbooking.dao;

import com.busbooking.model.Booking;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookingDAO {
    Long create(Booking booking) throws SQLException;
    Optional<Booking> findById(Long id) throws SQLException;
    List<Booking> findByUserId(Long userId) throws SQLException;
    List<Booking> findByBusId(Long busId) throws SQLException;
    List<Booking> findAll() throws SQLException;
    List<Integer> getBookedSeats(Long busId) throws SQLException;
    void update(Booking booking) throws SQLException;
    boolean cancel(Long bookingId) throws SQLException;
    void delete(Long id) throws SQLException;
}