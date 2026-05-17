package com.cinebook.dao;

import com.cinebook.model.Movie;
import com.cinebook.enums.Genre;
import com.cinebook.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MovieDAO — Handles all database operations for movies.
 *
 * OOP Concepts:
 * - Encapsulation: data access logic isolated here
 * - Single Responsibility: only handles movie DB operations
 */
public class MovieDAO {

    // INSERT
    public boolean addMovie(Movie movie) {
        String sql = """
                INSERT INTO movies (title, genre, duration, rating, price, poster)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, movie.getTitle());
            pstmt.setString(2, movie.getGenre().name());
            pstmt.setInt(3, movie.getDuration());
            pstmt.setString(4, movie.getRating());
            pstmt.setDouble(5, movie.getPrice());
            pstmt.setString(6, movie.getPoster());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[MovieDAO ERROR] " + e.getMessage());
            return false;
        }
    }

    // UPDATE
    public boolean updateMovie(Movie movie) {
        String sql = """
                UPDATE movies
                SET title=?, genre=?, duration=?, rating=?, price=?, poster=?
                WHERE movie_id=?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, movie.getTitle());
            pstmt.setString(2, movie.getGenre().name());
            pstmt.setInt(3, movie.getDuration());
            pstmt.setString(4, movie.getRating());
            pstmt.setDouble(5, movie.getPrice());
            pstmt.setString(6, movie.getPoster());
            pstmt.setInt(7, movie.getMovieId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[MovieDAO ERROR] " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean deleteMovie(int movieId) {
        String sql = "DELETE FROM movies WHERE movie_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, movieId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[MovieDAO ERROR] " + e.getMessage());
            return false;
        }
    }

    // GET ALL
    public List<Movie> getAllMovies() {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM movies ORDER BY title";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                movies.add(mapMovie(rs));
            }
        } catch (SQLException e) {
            System.err.println("[MovieDAO ERROR] " + e.getMessage());
        }
        return movies;
    }

    // SEARCH
    public List<Movie> searchMovies(String keyword) {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM movies WHERE title LIKE ? ORDER BY title";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                movies.add(mapMovie(rs));
            }
        } catch (SQLException e) {
            System.err.println("[MovieDAO ERROR] " + e.getMessage());
        }
        return movies;
    }

    // Map ResultSet to Movie object
    private Movie mapMovie(ResultSet rs) throws SQLException {
        return new Movie(
            rs.getInt("movie_id"),
            rs.getString("title"),
            Genre.valueOf(rs.getString("genre")),
            rs.getInt("duration"),
            rs.getString("rating"),
            rs.getDouble("price"),
            rs.getString("poster")
        );
    }
}