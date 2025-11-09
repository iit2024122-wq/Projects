package com.busbooking.dao.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

/**
 * Utility helpers for JDBC operations that require vendor-specific handling.
 */
public final class JdbcUtils {
    private static final Logger logger = LoggerFactory.getLogger(JdbcUtils.class);

    private JdbcUtils() {
        // Utility class
    }

    /**
     * Attempts to extract the generated primary key from the given statement.
     * Falls back to SQLite's last_insert_rowid() when getGeneratedKeys() is not supported.
     */
    public static Long extractGeneratedId(PreparedStatement stmt, Connection connection) throws SQLException {
        // First attempt the standard JDBC path.
        ResultSet keys = null;
        try {
            keys = stmt.getGeneratedKeys();
            if (keys != null && keys.next()) {
                return keys.getLong(1);
            }
        } catch (SQLFeatureNotSupportedException | AbstractMethodError e) {
            logger.debug("getGeneratedKeys() not supported by driver, using last_insert_rowid() fallback");
        } finally {
            if (keys != null) {
                try {
                    keys.close();
                } catch (SQLException ex) {
                    logger.trace("Failed to close generated keys result set", ex);
                }
            }
        }

        // Fallback for drivers that do not implement getGeneratedKeys (e.g., SQLite).
        try (Statement fallbackStmt = connection.createStatement();
             ResultSet rs = fallbackStmt.executeQuery("SELECT last_insert_rowid()")) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }

        throw new SQLException("Unable to retrieve generated key from statement");
    }
}
