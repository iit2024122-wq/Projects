package com.busbooking.db;

import com.busbooking.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static DatabaseConnection instance;
    private Connection connection;
    
    private DatabaseConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            DatabaseConfig.ensureDatabaseDirectory();
            this.connection = DriverManager.getConnection(DatabaseConfig.URL);
            enableForeignKeys(this.connection);
            logger.info("Database connection established successfully");
        } catch (ClassNotFoundException | SQLException e) {
            logger.error("Error establishing database connection: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to connect to the database", e);
        }
    }
    
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null || instance.getConnection() == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                DatabaseConfig.ensureDatabaseDirectory();
                connection = DriverManager.getConnection(DatabaseConfig.URL);
                enableForeignKeys(connection);
            }
        } catch (SQLException e) {
            logger.error("Error getting database connection: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get database connection", e);
        }
        return connection;
    }
    
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                logger.info("Database connection closed successfully");
            } catch (SQLException e) {
                logger.error("Error closing database connection: {}", e.getMessage(), e);
            }
        }
    }

    private void enableForeignKeys(Connection conn) {
        try (Statement pragmaStmt = conn.createStatement()) {
            pragmaStmt.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            logger.warn("Unable to enable foreign key support: {}", e.getMessage());
        }
    }
}