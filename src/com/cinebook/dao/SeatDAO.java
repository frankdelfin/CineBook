package com.cinebook.dao;

import com.cinebook.enums.SeatType;
import com.cinebook.model.Seat;
import com.cinebook.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SeatDAO — Handles all database operations for seats.
 *
 * OOP Concepts:
 * - Encapsulation: data access logic isolated here
 * - Single Responsibility: only handles seat DB operations
 */
public class SeatDAO {

    // Generate seats for a schedule if not yet generated
    public void generateSeatsForSchedule(int scheduleId) {
        if (seatsExist(scheduleId)) return;

        // Rows A-C = VIP (3 rows x 8 seats = 24 VIP seats)
        // Rows D-H = Regular (5 rows x 8 seats = 40 Regular seats)
        String[] vipRows     = {"A", "B", "C"};
        String[] regularRows = {"D", "E", "F", "G", "H"};
        int seatsPerRow = 8;

        List<Seat> seats = new ArrayList<>();

        for (String row : vipRows) {
            for (int i = 1; i <= seatsPerRow; i++) {
                seats.add(new Seat(scheduleId, row + i, SeatType.VIP));
            }
        }
        for (String row : regularRows) {
            for (int i = 1; i <= seatsPerRow; i++) {
                seats.add(new Seat(scheduleId, row + i, SeatType.REGULAR));
            }
        }

        String sql = "INSERT INTO seats (schedule_id, seat_number, seat_type) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (Seat seat : seats) {
                pstmt.setInt(1, seat.getScheduleId());
                pstmt.setString(2, seat.getSeatNumber());
                pstmt.setString(3, seat.getSeatType().name());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            System.out.println("[SeatDAO] Seats generated for schedule " + scheduleId);
        } catch (SQLException e) {
            System.err.println("[SeatDAO ERROR] " + e.getMessage());
        }
    }

    // GET ALL SEATS FOR A SCHEDULE
    public List<Seat> getSeatsBySchedule(int scheduleId) {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT * FROM seats WHERE schedule_id = ? ORDER BY seat_number";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, scheduleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                seats.add(new Seat(
                    rs.getInt("seat_id"),
                    rs.getInt("schedule_id"),
                    rs.getString("seat_number"),
                    SeatType.valueOf(rs.getString("seat_type")),
                    rs.getInt("is_taken") == 1
                ));
            }
        } catch (SQLException e) {
            System.err.println("[SeatDAO ERROR] " + e.getMessage());
        }
        return seats;
    }

    // MARK SEAT AS TAKEN
    public boolean takeSeat(int seatId) {
        String sql = "UPDATE seats SET is_taken = 1 WHERE seat_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, seatId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[SeatDAO ERROR] " + e.getMessage());
            return false;
        }
    }

    // RELEASE SEAT
    public boolean releaseSeat(int seatId) {
        String sql = "UPDATE seats SET is_taken = 0 WHERE seat_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, seatId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[SeatDAO ERROR] " + e.getMessage());
            return false;
        }
    }

    // CHECK IF SEATS ALREADY EXIST
    private boolean seatsExist(int scheduleId) {
        String sql = "SELECT COUNT(*) FROM seats WHERE schedule_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, scheduleId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("[SeatDAO ERROR] " + e.getMessage());
        }
        return false;
    }
}