package com.busbooking.config;

import java.nio.file.Paths;

public class DatabaseConfig {
    private static final String DB_FILE_NAME = "bus_booking.db";
    private static final String DB_PATH = Paths.get(System.getProperty("user.home"), "bus_booking", DB_FILE_NAME).toString();
    public static final String URL = "jdbc:sqlite:" + DB_PATH;
    
    public static final String USERNAME = "";
    public static final String PASSWORD = "";
    
    private DatabaseConfig() {
    }
    
    public static void ensureDatabaseDirectory() {
        java.io.File dbDir = new java.io.File(DB_PATH).getParentFile();
        if (!dbDir.exists()) {
            dbDir.mkdirs();
        }
    }
}