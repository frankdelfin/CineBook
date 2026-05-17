package com.cinebook.dao;

import com.cinebook.model.Schedule;
import com.cinebook.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ScheduleDAO — Handles all database operations for schedules.
 *
 * OOP Concepts:
 * - Encapsulation: data access logic isolated here
 * - Single Responsibility: only handles schedule DB operations
 */
public class ScheduleDAO {

    // INSERT
    public boolean addSchedule(Schedule schedule) {
        String sql = """
                INSERT INTO schedules (movie_id, room, show_date, show_time)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, schedule.getMovieId());
            pstmt.setString(2, schedule.getRoom());
            pstmt.setString(3, schedule.getShowDate());
            pstmt.setString(4, schedule.getShowTime());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[ScheduleDAO ERROR] " + e.getMessage());
            return false;
        }
    }

    // UPDATE
    public boolean updateSchedule(Schedule schedule) {
        String sql = """
                UPDATE schedules
                SET movie_id=?, room=?, show_date=?, show_time=?
                WHERE schedule_id=?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, schedule.getMovieId());
            pstmt.setString(2, schedule.getRoom());
            pstmt.setString(3, schedule.getShowDate());
            pstmt.setString(4, schedule.getShowTime());
            pstmt.setInt(5, schedule.getScheduleId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[ScheduleDAO ERROR] " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean deleteSchedule(int scheduleId) {
        String sql = "DELETE FROM schedules WHERE schedule_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, scheduleId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[ScheduleDAO ERROR] " + e.getMessage());
            return false;
        }
    }

    // GET ALL — joins with movies to get title
    public List<Schedule> getAllSchedules() {
        List<Schedule> schedules = new ArrayList<>();
        String sql = """
                SELECT s.schedule_id, s.movie_id, m.title,
                       s.room, s.show_date, s.show_time
                FROM schedules s
                JOIN movies m ON s.movie_id = m.movie_id
                ORDER BY s.show_date, s.show_time
                """;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                schedules.add(new Schedule(
                    rs.getInt("schedule_id"),
                    rs.getInt("movie_id"),
                    rs.getString("title"),
                    rs.getString("room"),
                    rs.getString("show_date"),
                    rs.getString("show_time")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[ScheduleDAO ERROR] " + e.getMessage());
        }
        return schedules;
    }

    // GET BY MOVIE
    public List<Schedule> getSchedulesByMovie(int movieId) {
        List<Schedule> schedules = new ArrayList<>();
        String sql = """
                SELECT s.schedule_id, s.movie_id, m.title,
                       s.room, s.show_date, s.show_time
                FROM schedules s
                JOIN movies m ON s.movie_id = m.movie_id
                WHERE s.movie_id = ?
                ORDER BY s.show_date, s.show_time
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, movieId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                schedules.add(new Schedule(
                    rs.getInt("schedule_id"),
                    rs.getInt("movie_id"),
                    rs.getString("title"),
                    rs.getString("room"),
                    rs.getString("show_date"),
                    rs.getString("show_time")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[ScheduleDAO ERROR] " + e.getMessage());
        }
        return schedules;
    }
}