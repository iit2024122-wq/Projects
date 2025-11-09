package com.busbooking.service;

import com.busbooking.model.Bus;
import com.busbooking.dao.BusDAO;
import com.busbooking.dao.impl.BusDAOImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BusService {
    private static final Logger logger = LoggerFactory.getLogger(BusService.class);
    private final BusDAO busDAO;
    
    public BusService() {
        this.busDAO = new BusDAOImpl();
    }
    
    public List<Bus> getAllAvailableBuses() {
        try {
            return busDAO.findAllAvailable();
        } catch (SQLException e) {
            logger.error("Error getting available buses", e);
            return new ArrayList<>();
        }
    }
    
    public List<Bus> getAllBuses() {
        try {
            return busDAO.findAll();
        } catch (SQLException e) {
            logger.error("Error retrieving all buses", e);
            return new ArrayList<>();
        }
    }

    public List<Bus> searchBuses(String keyword) {
        try {
            if (keyword == null || keyword.isBlank()) {
                return busDAO.findAllAvailable();
            }
            return busDAO.search(keyword);
        } catch (SQLException e) {
            logger.error("Error searching buses", e);
            return new ArrayList<>();
        }
    }
    
    public List<Bus> searchBuses(String source, String destination) {
        try {
            return busDAO.findAvailableByRoute(source, destination);
        } catch (SQLException e) {
            logger.error("Error searching buses by route", e);
            return new ArrayList<>();
        }
    }

    public Bus getBusByNumber(String busNumber) {
        try {
            return busDAO.findByBusNumber(busNumber).orElse(null);
        } catch (SQLException e) {
            logger.error("Error getting bus by number", e);
            return null;
        }
    }
    
    public Bus getBusById(Long busId) {
        try {
            return busDAO.findById(busId).orElse(null);
        } catch (SQLException e) {
            logger.error("Error getting bus by id", e);
            return null;
        }
    }

    public boolean addBus(Bus bus) {
        try {
            Long id = busDAO.create(bus);
            bus.setId(id);
            return true;
        } catch (SQLException e) {
            logger.error("Error adding bus {}", bus.getBusNumber(), e);
            return false;
        }
    }

    public boolean updateBus(Bus bus) {
        try {
            busDAO.update(bus);
            return true;
        } catch (SQLException e) {
            logger.error("Error updating bus {}", bus.getId(), e);
            return false;
        }
    }

    public boolean deleteBus(Long busId) {
        try {
            busDAO.delete(busId);
            return true;
        } catch (SQLException e) {
            logger.error("Error deleting bus {}", busId, e);
            return false;
        }
    }

    public void updateBusSeats(Long busId, int seatCount) {
        try {
            busDAO.updateAvailableSeats(busId, seatCount);
        } catch (SQLException e) {
            logger.error("Error updating bus seats", e);
        }
    }

    public void adjustAvailableSeats(Long busId, int delta) {
        updateBusSeats(busId, delta);
    }
}