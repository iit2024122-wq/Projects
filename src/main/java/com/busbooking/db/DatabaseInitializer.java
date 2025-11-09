package com.busbooking.db;

import com.busbooking.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    private static final String[] INIT_QUERIES = {
        """
        CREATE TABLE IF NOT EXISTS users (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            username TEXT NOT NULL UNIQUE,
            password TEXT NOT NULL,
            email TEXT,
            full_name TEXT,
            phone_number TEXT,
            is_admin INTEGER NOT NULL DEFAULT 0,
            created_at TEXT DEFAULT CURRENT_TIMESTAMP,
            updated_at TEXT DEFAULT CURRENT_TIMESTAMP
        )
        """,

        """
        CREATE TABLE IF NOT EXISTS buses (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            bus_number TEXT NOT NULL UNIQUE,
            source TEXT NOT NULL,
            destination TEXT NOT NULL,
            departure_time TEXT NOT NULL,
            arrival_time TEXT,
            total_seats INTEGER NOT NULL,
            available_seats INTEGER NOT NULL DEFAULT 0,
            fare REAL NOT NULL,
            bus_type TEXT,
            created_at TEXT DEFAULT CURRENT_TIMESTAMP,
            updated_at TEXT DEFAULT CURRENT_TIMESTAMP
        )
        """,

        """
        CREATE TABLE IF NOT EXISTS bookings (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            bus_id INTEGER NOT NULL,
            seat_number INTEGER NOT NULL,
            booking_time TEXT NOT NULL,
            total_fare REAL NOT NULL,
            status TEXT NOT NULL DEFAULT 'CONFIRMED',
            payment_id TEXT,
            comments TEXT,
            created_at TEXT DEFAULT CURRENT_TIMESTAMP,
            updated_at TEXT DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
            FOREIGN KEY (bus_id) REFERENCES buses(id) ON DELETE CASCADE
        )
        """,

        """
        CREATE INDEX IF NOT EXISTS idx_users_username ON users(username)
        """,
        """
        CREATE INDEX IF NOT EXISTS idx_buses_route ON buses(source, destination, departure_time)
        """,
        """
        CREATE INDEX IF NOT EXISTS idx_bookings_user ON bookings(user_id)
        """,
        """
        CREATE INDEX IF NOT EXISTS idx_bookings_status ON bookings(status)
        """
    };

    private static final String[] BUS_SEED_QUERIES = {
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'NB101', 'New Delhi', 'Mumbai', '2025-11-09T07:30:00', '2025-11-09T20:30:00', 48, 48, 1599.00, 'Volvo AC Sleeper'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'NB101')
        """,
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'NB102', 'Mumbai', 'New Delhi', '2025-11-09T21:00:00', '2025-11-10T09:00:00', 50, 50, 1549.00, 'Volvo Multi-Axle'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'NB102')
        """,

        // Northern and eastern corridors
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'NE201', 'New Delhi', 'Kolkata', '2025-11-09T18:00:00', '2025-11-10T11:30:00', 45, 45, 1699.00, 'Luxury Sleeper'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'NE201')
        """,
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'NE202', 'Kolkata', 'New Delhi', '2025-11-10T19:00:00', '2025-11-11T10:30:00', 45, 45, 1699.00, 'Luxury Sleeper'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'NE202')
        """,

        // Southern corridors
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'SC301', 'Bengaluru', 'Chennai', '2025-11-09T06:30:00', '2025-11-09T11:45:00', 40, 40, 799.00, 'AC Seater'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'SC301')
        """,
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'SC302', 'Chennai', 'Bengaluru', '2025-11-09T18:00:00', '2025-11-09T23:15:00', 40, 40, 799.00, 'AC Seater'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'SC302')
        """,

        // Western and southern capitals
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'WS401', 'Mumbai', 'Bengaluru', '2025-11-09T20:30:00', '2025-11-10T10:30:00', 52, 52, 1899.00, 'Sleeper Coach'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'WS401')
        """,
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'WS402', 'Bengaluru', 'Mumbai', '2025-11-10T19:00:00', '2025-11-11T09:00:00', 52, 52, 1899.00, 'Sleeper Coach'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'WS402')
        """,

    // North to south metro connectivity
    """
    INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
    SELECT 'NS701', 'New Delhi', 'Bengaluru', '2025-11-09T17:00:00', '2025-11-10T09:30:00', 50, 50, 2199.00, 'Executive Sleeper'
    WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'NS701')
    """,
    """
    INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
    SELECT 'NS702', 'Bengaluru', 'New Delhi', '2025-11-10T18:30:00', '2025-11-11T11:45:00', 50, 50, 2199.00, 'Executive Sleeper'
    WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'NS702')
    """,
    """
    INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
    SELECT 'NS703', 'New Delhi', 'Hyderabad', '2025-11-09T19:15:00', '2025-11-10T10:45:00', 46, 46, 1999.00, 'Premium AC Sleeper'
    WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'NS703')
    """,
    """
    INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
    SELECT 'NS704', 'Hyderabad', 'New Delhi', '2025-11-10T20:15:00', '2025-11-11T11:30:00', 46, 46, 1999.00, 'Premium AC Sleeper'
    WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'NS704')
    """,

    // Southern loop covering Hyderabad and Chennai
    """
    INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
    SELECT 'SO801', 'Hyderabad', 'Chennai', '2025-11-09T07:45:00', '2025-11-09T14:00:00', 44, 44, 999.00, 'AC Semi-Sleeper'
    WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'SO801')
    """,
    """
    INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
    SELECT 'SO802', 'Chennai', 'Hyderabad', '2025-11-09T20:00:00', '2025-11-10T02:15:00', 44, 44, 999.00, 'AC Semi-Sleeper'
    WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'SO802')
    """,

        // Central and northern capitals
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'CN501', 'Bhopal', 'New Delhi', '2025-11-09T22:00:00', '2025-11-10T07:00:00', 44, 44, 1099.00, 'Deluxe Sleeper'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'CN501')
        """,
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'CN502', 'New Delhi', 'Bhopal', '2025-11-10T21:30:00', '2025-11-11T06:30:00', 44, 44, 1099.00, 'Deluxe Sleeper'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'CN502')
        """,

        // Eastern and southern capitals
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'ES601', 'Kolkata', 'Bhubaneswar', '2025-11-09T14:30:00', '2025-11-09T19:45:00', 42, 42, 599.00, 'AC Seater'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'ES601')
        """,
        """
        INSERT INTO buses (bus_number, source, destination, departure_time, arrival_time, total_seats, available_seats, fare, bus_type)
        SELECT 'ES602', 'Bhubaneswar', 'Kolkata', '2025-11-10T07:00:00', '2025-11-10T12:15:00', 42, 42, 599.00, 'AC Seater'
        WHERE NOT EXISTS (SELECT 1 FROM buses WHERE bus_number = 'ES602')
        """
    };

    public static void initializeDatabase() {
        DatabaseConfig.ensureDatabaseDirectory();
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            
            for (String query : INIT_QUERIES) {
                stmt.execute(query);
            }

            stmt.executeUpdate(
                """
                INSERT INTO users (username, password, email, full_name, phone_number, is_admin)
                SELECT 'admin', 'admin123', 'admin@busbooking.com', 'System Admin', 'N/A', 1
                WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin')
                """
            );

            for (String insertBus : BUS_SEED_QUERIES) {
                stmt.executeUpdate(insertBus);
            }

            logger.info("Database initialized successfully");
            
        } catch (Exception e) {
            logger.error("Error initializing database", e);
            throw new RuntimeException("Failed to initialize database", e);
        }
    }
}