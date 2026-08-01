package com.hotel.db;

import java.sql.*;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:hotel.db";
    private static Connection conn;

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(URL);
        }
        return conn;
    }

    public static void initialize() {
        try (Connection c = getConnection(); Statement stmt = c.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS rooms (
                    room_no     TEXT PRIMARY KEY,
                    type        TEXT NOT NULL,
                    ac          INTEGER NOT NULL,
                    price       REAL NOT NULL,
                    status      TEXT DEFAULT 'Available'
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS bookings (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    name        TEXT NOT NULL,
                    contact     TEXT,
                    email       TEXT,
                    room_no     TEXT NOT NULL,
                    check_in    TEXT NOT NULL,
                    check_out   TEXT NOT NULL,
                    payment     TEXT NOT NULL,
                    discount    REAL DEFAULT 0,
                    food        INTEGER DEFAULT 0,
                    laundry     INTEGER DEFAULT 0,
                    total       REAL,
                    status      TEXT DEFAULT 'Active'
                )
            """);

            System.out.println("Database initialized.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}