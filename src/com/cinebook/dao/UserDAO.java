package com.cinebook.dao;

import com.cinebook.model.User;
import com.cinebook.model.Admin;
import com.cinebook.model.Customer;
import com.cinebook.utils.DBConnection;
import java.sql.*;

/**
 * UserDAO — Handles all database operations for users.
 *
 * OOP Concepts:
 * - Encapsulation: data access logic is isolated here
 * - Polymorphism: returns User (Admin or Customer) based on role
 */
public class UserDAO {

    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int id       = rs.getInt("user_id");
                String name  = rs.getString("name");
                String uname = rs.getString("username");
                String pass  = rs.getString("password");
                String role  = rs.getString("role");

                // Polymorphism — return correct subclass based on role
                if (role.equals("ADMIN")) {
                    return new Admin(id, name, uname, pass);
                } else {
                    return new Customer(id, name, uname, pass);
                }
            }

        } catch (SQLException e) {
            System.err.println("[UserDAO ERROR] " + e.getMessage());
        }

        return null; // login failed
    }

    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("[UserDAO ERROR] " + e.getMessage());
        }

        return false;
    }
}