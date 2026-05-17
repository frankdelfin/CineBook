package com.cinebook.utils;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        createUsersTable();
        createMoviesTable();
        createSchedulesTable();
        createSeatsTable();
        createBookingsTable();
    }

    private static void createUsersTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS users (
                    user_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                    name      TEXT NOT NULL,
                    username  TEXT NOT NULL UNIQUE,
                    password  TEXT NOT NULL,
                    role      TEXT NOT NULL CHECK(role IN ('ADMIN', 'CUSTOMER'))
                );
                """;
        executeSQL(sql, "Users");
    }

    private static void createMoviesTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS movies (
                    movie_id  INTEGER PRIMARY KEY AUTOINCREMENT,
                    title     TEXT NOT NULL,
                    genre     TEXT NOT NULL,
                    duration  INTEGER NOT NULL,
                    rating    TEXT NOT NULL,
                    price     REAL NOT NULL,
                    poster    TEXT
                );
                """;
        executeSQL(sql, "Movies");
    }

    private static void createSchedulesTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS schedules (
                    schedule_id  INTEGER PRIMARY KEY AUTOINCREMENT,
                    movie_id     INTEGER NOT NULL,
                    room         TEXT NOT NULL,
                    show_date    TEXT NOT NULL,
                    show_time    TEXT NOT NULL,
                    FOREIGN KEY (movie_id) REFERENCES movies(movie_id)
                );
                """;
        executeSQL(sql, "Schedules");
    }

    private static void createSeatsTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS seats (
                    seat_id      INTEGER PRIMARY KEY AUTOINCREMENT,
                    schedule_id  INTEGER NOT NULL,
                    seat_number  TEXT NOT NULL,
                    seat_type    TEXT NOT NULL CHECK(seat_type IN ('REGULAR', 'VIP')),
                    is_taken     INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY (schedule_id) REFERENCES schedules(schedule_id)
                );
                """;
        executeSQL(sql, "Seats");
    }

    private static void createBookingsTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS bookings (
                    booking_id    INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id       INTEGER NOT NULL,
                    schedule_id   INTEGER NOT NULL,
                    seat_id       INTEGER NOT NULL,
                    movie_title   TEXT NOT NULL,
                    seat_number   TEXT NOT NULL,
                    seat_type     TEXT NOT NULL,
                    total_price   REAL NOT NULL,
                    booking_date  TEXT NOT NULL,
                    status        TEXT NOT NULL DEFAULT 'CONFIRMED',
                    FOREIGN KEY (user_id)     REFERENCES users(user_id),
                    FOREIGN KEY (schedule_id) REFERENCES schedules(schedule_id),
                    FOREIGN KEY (seat_id)     REFERENCES seats(seat_id)
                );
                """;
        executeSQL(sql, "Bookings");
    }

    private static void executeSQL(String sql, String tableName) {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("[DB] " + tableName + " table ready.");
        } catch (SQLException e) {
            System.err.println("[DB ERROR] " + e.getMessage());
        }
    }
}