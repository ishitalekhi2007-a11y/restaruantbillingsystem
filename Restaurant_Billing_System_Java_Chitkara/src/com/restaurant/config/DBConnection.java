package com.restaurant.config;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * DBConnection - Manages MySQL Database Connectivity using JDBC.
 * 
 * Chitkara University Syllabus Concepts Covered:
 * - JDBC Architecture: DriverManager, Connection, Statement
 * - Static initialization blocks & static utility methods
 * - Exception Handling (try-catch-finally, SQLException)
 * - Safe resource management
 */
public class DBConnection {

    // Default configuration constants (used if db.properties is missing)
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/restaurant_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;
    private static boolean driverLoaded = false;

    // Static Initialization Block: Runs once when class is loaded into JVM
    static {
        loadConfiguration();
        try {
            Class.forName(DRIVER_CLASS);
            driverLoaded = true;
        } catch (ClassNotFoundException e) {
            System.err.println("[WARNING] MySQL JDBC Driver not found in classpath.");
            System.err.println("Ensure mysql-connector-j-8.x.x.jar is in the lib/ folder.");
            driverLoaded = false;
        }
    }

    /**
     * Loads database credentials from db.properties if present.
     */
    private static void loadConfiguration() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream("db.properties")) {
            props.load(in);
            dbUrl = props.getProperty("db.url", DEFAULT_URL);
            dbUser = props.getProperty("db.user", DEFAULT_USER);
            dbPassword = props.getProperty("db.password", DEFAULT_PASSWORD);
        } catch (Exception e) {
            // Fallback to defaults
            dbUrl = DEFAULT_URL;
            dbUser = DEFAULT_USER;
            dbPassword = DEFAULT_PASSWORD;
        }
    }

    /**
     * Obtains a new database connection from DriverManager.
     * 
     * @return Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        if (!driverLoaded) {
            try {
                Class.forName(DRIVER_CLASS);
                driverLoaded = true;
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found: " + DRIVER_CLASS, e);
            }
        }
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    /**
     * Checks whether the MySQL database is reachable.
     * 
     * @return true if connection succeeds, false otherwise
     */
    public static boolean isDatabaseAvailable() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Helper to safely close JDBC Connection
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    // Getters and Setters for dynamic credential adjustment (e.g. from user input)
    public static String getDbUrl() { return dbUrl; }
    public static void setDbUrl(String url) { dbUrl = url; }
    public static String getDbUser() { return dbUser; }
    public static void setDbUser(String user) { dbUser = user; }
    public static String getDbPassword() { return dbPassword; }
    public static void setDbPassword(String password) { dbPassword = password; }
}
