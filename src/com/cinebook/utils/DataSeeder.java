package com.cinebook.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DataSeeder — Inserts default data into the database on first run.
 *
 * Purpose:
 * - Creates a default admin account if none exists
 * - Safe to run every startup — checks before inserting
 */
public class DataSeeder {

    public static void seed() {
        seedAdminAccount();
    }

    private static void seedAdminAccount() {
        // Check if any admin already exists
        String checkSql = "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'";
        String insertSql = """
                INSERT INTO users (name, username, password, role)
                VALUES ('Administrator', 'admin', 'admin123', 'ADMIN')
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                // No admin found — insert default admin
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.executeUpdate();
                    System.out.println("[Seeder] Default admin account created.");
                    System.out.println("[Seeder] Username: admin | Password: admin123");
                }
            } else {
                System.out.println("[Seeder] Admin account already exists.");
            }

        } catch (SQLException e) {
            System.err.println("[Seeder ERROR] " + e.getMessage());
        }
    }
}