package com.busbooking.service;

import com.busbooking.dao.UserDAO;
import com.busbooking.dao.impl.UserDAOImpl;
import com.busbooking.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAOImpl();
    }

    public User authenticateUser(String username, String password) throws SQLException {
        logger.debug("Authenticating user: {}", username);
        if (username == null || password == null) {
            return null;
        }

        Optional<User> userOpt = userDAO.findByUsername(username);
        if (userOpt.isPresent() && password.equals(userOpt.get().getPassword())) {
            return userOpt.get();
        }
        return null;
    }

    public boolean register(String username, String password) throws SQLException {
        logger.debug("Registering new user: {}", username);
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        if (userDAO.findByUsername(username).isPresent()) {
            return false;
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password);
        newUser.setRole("USER");
        return userDAO.create(newUser) != null;
    }

    public boolean createUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User details are required");
        }

        String username = user.getUsername();
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        try {
            logger.debug("Creating user: {}", username);
            if (userDAO.findByUsername(username).isPresent()) {
                throw new IllegalArgumentException("Username already exists");
            }
            return userDAO.create(user) != null;
        } catch (SQLException e) {
            logger.error("Error creating user {}", username, e);
            throw new IllegalStateException("Unable to create user. Please try again.", e);
        }
    }

    public User getUserById(Long id) {
        try {
            logger.debug("Fetching user by ID: {}", id);
            return userDAO.findById(id).orElse(null);
        } catch (SQLException e) {
            logger.error("Error fetching user {}", id, e);
            return null;
        }
    }

    public User getUserByUsername(String username) {
        try {
            logger.debug("Fetching user by username: {}", username);
            return userDAO.findByUsername(username).orElse(null);
        } catch (SQLException e) {
            logger.error("Error fetching user {}", username, e);
            return null;
        }
    }

    public List<User> getAllUsers() {
        try {
            logger.debug("Fetching all users");
            return userDAO.findAll();
        } catch (SQLException e) {
            logger.error("Error fetching users", e);
            return Collections.emptyList();
        }
    }

    public boolean updateUser(User user) {
        try {
            logger.debug("Updating user: {}", user.getUsername());
            userDAO.update(user);
            return true;
        } catch (SQLException e) {
            logger.error("Error updating user {}", user.getUsername(), e);
            return false;
        }
    }

    public boolean deleteUser(Long id) {
        try {
            logger.debug("Deleting user with ID: {}", id);
            userDAO.delete(id);
            return true;
        } catch (SQLException e) {
            logger.error("Error deleting user {}", id, e);
            return false;
        }
    }

    public boolean login(String username, String password) {
        try {
            logger.debug("Attempting login for user: {}", username);
            return userDAO.validateCredentials(username, password);
        } catch (SQLException e) {
            logger.error("Error during login for user {}", username, e);
            return false;
        }
    }

    public boolean isUserAdmin(String username) {
        try {
            logger.debug("Checking admin status for user: {}", username);
            return userDAO.isAdmin(username);
        } catch (SQLException e) {
            logger.error("Error checking admin status for user {}", username, e);
            return false;
        }
    }
}