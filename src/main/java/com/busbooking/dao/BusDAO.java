package com.busbooking.dao;

import com.busbooking.model.Bus;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BusDAO {
    Long create(Bus bus) throws SQLException;
    Optional<Bus> findById(Long id) throws SQLException;
    Optional<Bus> findByBusNumber(String busNumber) throws SQLException;
    List<Bus> findAll() throws SQLException;
    List<Bus> findAllAvailable() throws SQLException;
    List<Bus> search(String keyword) throws SQLException;
    List<Bus> findAvailableByRoute(String source, String destination) throws SQLException;
    void update(Bus bus) throws SQLException;
    void updateAvailableSeats(Long busId, int seatDelta) throws SQLException;
    void delete(Long id) throws SQLException;
}