package com.cinebook.dao;

import com.cinebook.model.Booking;
import com.cinebook.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BookingDAO — Handles all database operations for bookings.
 *
 * OOP Concepts:
 * - Encapsulation: data access logic isolated here
 * - Single Responsibility: only handles booking DB operations
 */
public class BookingDAO {

    // INSERT booking
    public boolean addBooking(Booking booking) {
        String sql = """
                INSERT INTO bookings
                (user_id, schedule_id, seat_id, movie_title,
                 seat_number, seat_type, total_price, booking_date, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1,    booking.getUserId());
            pstmt.setInt(2,    booking.getScheduleId());
            pstmt.setInt(3,    booking.getSeatId());
            pstmt.setString(4, booking.getMovieTitle());
            pstmt.setString(5, booking.getSeatNumber());
            pstmt.setString(6, booking.getSeatType());
            pstmt.setDouble(7, booking.getTotalPrice());
            pstmt.setString(8, booking.getBookingDate());
            pstmt.setString(9, booking.getStatus());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[BookingDAO ERROR] " + e.getMessage());
            return false;
        }
    }

    // GET bookings by user
    public List<Booking> getBookingsByUser(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = """
                SELECT * FROM bookings
                WHERE user_id = ?
                ORDER BY booking_date DESC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO ERROR] " + e.getMessage());
        }
        return bookings;
    }

    // GET all bookings (admin)
    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                bookings.add(mapBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO ERROR] " + e.getMessage());
        }
        return bookings;
    }

    // GET total revenue
    public double getTotalRevenue() {
        String sql = "SELECT SUM(total_price) FROM bookings WHERE status = 'CONFIRMED'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("[BookingDAO ERROR] " + e.getMessage());
        }
        return 0;
    }

    // GET total booking count
    public int getTotalBookings() {
        String sql = "SELECT COUNT(*) FROM bookings WHERE status = 'CONFIRMED'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[BookingDAO ERROR] " + e.getMessage());
        }
        return 0;
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        return new Booking(
            rs.getInt("booking_id"),
            rs.getInt("user_id"),
            rs.getInt("schedule_id"),
            rs.getInt("seat_id"),
            rs.getString("movie_title"),
            rs.getString("seat_number"),
            rs.getString("seat_type"),
            rs.getDouble("total_price"),
            rs.getString("booking_date"),
            rs.getString("status")
        );
    }
}