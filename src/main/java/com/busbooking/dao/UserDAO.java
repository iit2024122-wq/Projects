package com.busbooking.dao;

import com.busbooking.model.User;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface UserDAO {
    Long create(User user) throws SQLException;
    Optional<User> findById(Long id) throws SQLException;
    Optional<User> findByUsername(String username) throws SQLException;
    List<User> findAll() throws SQLException;
    void update(User user) throws SQLException;
    void delete(Long id) throws SQLException;
    boolean validateCredentials(String username, String password) throws SQLException;
    boolean isAdmin(String username) throws SQLException;
}