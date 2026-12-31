package com.oasis.reservation.db;

import com.oasis.reservation.util.PasswordUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {
    private static final String DB_FILE = "reservation_system.db";
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_FILE;

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(JDBC_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initializeDatabase() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT NOT NULL UNIQUE,
                        password_hash TEXT NOT NULL,
                        full_name TEXT NOT NULL
                    );
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS trains (
                        train_number INTEGER PRIMARY KEY,
                        train_name TEXT NOT NULL,
                        source_station TEXT NOT NULL,
                        destination_station TEXT NOT NULL
                    );
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS reservations (
                        pnr TEXT PRIMARY KEY,
                        passenger_name TEXT NOT NULL,
                        train_number INTEGER NOT NULL,
                        train_name TEXT NOT NULL,
                        class_type TEXT NOT NULL,
                        journey_date TEXT NOT NULL,
                        source_station TEXT NOT NULL,
                        destination_station TEXT NOT NULL,
                        booked_by TEXT NOT NULL,
                        booked_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                        FOREIGN KEY (train_number) REFERENCES trains(train_number)
                    );
                    """);

            seedUsers(conn);
            seedTrains(conn);
        }
    }

    private static void seedUsers(Connection conn) throws SQLException {
        if (getRowCount(conn, "users") > 0) {
            return;
        }
        String sql = "INSERT INTO users (username, password_hash, full_name) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "admin");
            ps.setString(2, PasswordUtil.hashPassword("admin123"));
            ps.setString(3, "System Administrator");
            ps.executeUpdate();

            ps.setString(1, "demo");
            ps.setString(2, PasswordUtil.hashPassword("demo123"));
            ps.setString(3, "Demo Passenger");
            ps.executeUpdate();
        }
    }

    private static void seedTrains(Connection conn) throws SQLException {
        if (getRowCount(conn, "trains") > 0) {
            return;
        }
        Object[][] trains = {
                {12951, "Mumbai Rajdhani Express", "Mumbai Central", "New Delhi"},
                {12301, "Howrah Rajdhani Express", "Howrah Junction", "New Delhi"},
                {12009, "Mumbai Shatabdi Express", "Mumbai Central", "Ahmedabad Junction"},
                {12627, "Karnataka Express", "KSR Bengaluru", "New Delhi"},
                {12723, "Telangana Express", "Hyderabad Deccan", "New Delhi"},
                {12839, "Chennai Mail", "Howrah Junction", "MGR Chennai Central"},
                {12424, "Dibrugarh Rajdhani", "New Delhi", "Dibrugarh"},
                {22436, "Vande Bharat Express", "New Delhi", "Varanasi Junction"},
                {12622, "Tamil Nadu Express", "New Delhi", "MGR Chennai Central"},
                {12925, "Paschim Express", "Bandra Terminus", "Amritsar Junction"},
                {12760, "Charminar Express", "Hyderabad Deccan", "MGR Chennai Central"},
                {16031, "Andaman Express", "MGR Chennai Central", "Jammu Tawi"}
        };

        String sql = "INSERT INTO trains (train_number, train_name, source_station, destination_station) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] t : trains) {
                ps.setInt(1, (Integer) t[0]);
                ps.setString(2, (String) t[1]);
                ps.setString(3, (String) t[2]);
                ps.setString(4, (String) t[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static int getRowCount(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
